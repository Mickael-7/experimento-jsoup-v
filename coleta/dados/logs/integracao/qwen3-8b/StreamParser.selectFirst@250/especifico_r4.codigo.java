package org.jsoup.parser;

import org.jsoup.Connection;
import org.jsoup.helper.Validate;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.Evaluator;
import org.jsoup.select.EvaluatorInternals;
import org.jsoup.select.NodeVisitor;
import org.jsoup.select.Selector;
import org.jspecify.annotations.Nullable;

import java.io.Closeable;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class StreamParser implements Closeable {
    final private Parser parser;
    final TreeBuilder treeBuilder;
    final private ElementIterator it = new ElementIterator();
    @Nullable private Document document;
    private boolean stopped = true;

    public StreamParser(Parser parser) {
        this.parser = parser;
        treeBuilder = parser.getTreeBuilder().newInstance();
        treeBuilder.nodeListener(it);
    }

    public StreamParser parse(Reader input, String baseUri) {
        close();
        it.reset();
        treeBuilder.initialiseParse(input, baseUri, parser);
        document = treeBuilder.doc;
        return this;
    }

    public StreamParser parse(String input, String baseUri) {
        return parse(new StringReader(input), baseUri);
    }

    public StreamParser parseFragment(Reader input, @Nullable Element context, String baseUri) {
        parse(input, baseUri);
        treeBuilder.initialiseParseFragment(context);
        return this;
    }

    public StreamParser parseFragment(String input, @Nullable Element context, String baseUri) {
        return parseFragment(new StringReader(input), context, baseUri);
    }

    public Stream<Element> stream() {
        return StreamSupport.stream(
            Spliterators.spliteratorUnknownSize(
                it, Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.ORDERED),
            false);
    }

    public Iterator<Element> iterator() {
        return it;
    }

    public StreamParser stop() {
        stopped = true;
        return this;
    }

    @Override public void close() {
        it.deferOpenElements();
        stopped = true;
        treeBuilder.closeParse();
    }

    public Document document() {
        Validate.notNull(document, "Must run parse() before calling.");
        return document;
    }

    public Document complete() throws IOException {
        Document doc = document();
        treeBuilder.runParser();
        return doc;
    }

    public List<Node> completeFragment() throws IOException {
        treeBuilder.runParser();
        return treeBuilder.completeParseFragment();
    }

    public @Nullable Element selectFirst(String query) throws IOException {
        return selectFirst(Selector.evaluatorOf(query));
    }

    public Element expectFirst(String query) throws IOException {
        return Validate.expectNotNull(
            selectFirst(query),
            "No elements matched the query '%s' in the document."
            , query
        );
    }

    public @Nullable Element selectFirst(Evaluator eval) throws IOException {
        final Document doc = document();
        Element first = doc.selectFirst(eval);
        if (first != null && it.isPending(first)) {
            if (!it.awaitReady(first)) return null;
            first = doc.selectFirst(eval);
        }
        if (first != null && !it.isPending(first)) return first;
        return reconcileSelectFirst(eval, doc, it);
    }

    public @Nullable Element selectNext(String query) throws IOException {
        return selectNext(Selector.evaluatorOf(query));
    }

    public Element expectNext(String query) throws IOException {
        return Validate.expectNotNull(
            selectNext(query),
            "No elements matched the query '%s' in the document."
            , query
        );
    }

    public @Nullable Element selectNext(Evaluator eval) throws IOException {
        try {
            final Document doc = document();
            return EvaluatorInternals.stream(eval, doc, stream())
                .findFirst()
                .orElse(null);
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }

    final class ElementIterator implements Iterator<Element>, NodeVisitor {
        final private Queue<Element> emitQueue = new LinkedList<>();
        final private HashSet<Element> deferredEls = new HashSet<>();
        private @Nullable Element current;
        private @Nullable Element next;
        private @Nullable Element tail;

        void reset() {
            emitQueue.clear();
            deferredEls.clear();
            current = next = tail = null;
            stopped = false;
        }

        void deferOpenElements() {
            treeBuilder.copyOpenElementsTo(deferredEls);
        }

        boolean isReady(Element element) {
            return current == element || next == element || emitQueue.contains(element);
        }

        boolean isPending(Element element) {
            return !treeBuilder.isComplete() &&
                (element == treeBuilder.doc || treeBuilder.isOpen(element) || deferredEls.contains(element));
        }

        boolean awaitReady(Element element) throws IOException {
            try {
                while (isPending(element) && !stopped) {
                    if (!hasNext()) break;
                    if (isPending(element)) next();
                }
                return !isPending(element);
            } catch (UncheckedIOException e) {
                throw e.getCause();
            }
        }

        void queueForEmission(Element element) {
            deferredEls.remove(element);
            emitQueue.add(element);
        }

        @Override public boolean hasNext() {
            maybeFindNext();
            return next != null;
        }

        @Override public Element next() {
            maybeFindNext();
            if (next == null) throw new NoSuchElementException();
            current = next;
            next = null;
            return current;
        }

        private void maybeFindNext() {
            if (stopped || next != null) return;

            if (!emitQueue.isEmpty()) {
                next = emitQueue.remove();
                return;
            }

            while (treeBuilder.stepParser()) {
                if (!emitQueue.isEmpty()) {
                    next = emitQueue.remove();
                    return;
                }
            }
            close();

            if (tail != null) {
                deferredEls.remove(tail);
                next = tail;
                tail = null;
            }
        }

        @Override public void remove() {
            if (current == null) throw new NoSuchElementException();
            current.remove();
        }

        @Override public void head(Node node, int depth) {
            if (node instanceof Element) {
                Element prev = node.previousElementSibling();
                if (prev != null) {
                    queueForEmission(prev);
                    if (tail == prev) tail = null;
                }
            }
        }

        @Override public void tail(Node node, int depth) {
            if (node instanceof Element) {
                tail = (Element) node;
                if (!isReady(tail)) deferredEls.add(tail);
                Element lastChild = tail.lastElementChild();
                if (lastChild != null) queueForEmission(lastChild);
                if (tail == treeBuilder.doc) deferredEls.clear();
            }
        }
    }

    private Element reconcileSelectFirst(Evaluator eval, Document doc, ElementIterator it) throws IOException {
        Element emitted = selectNext(eval);
        if (emitted == null) {
            if (!treeBuilder.isComplete()) return null;
            return doc.selectFirst(eval);
        }

        while ((first = doc.selectFirst(eval)) != null && it.isPending(first)) {
            if (!it.awaitReady(first)) return null;
        }
        return first != null ? first : emitted;
    }
}