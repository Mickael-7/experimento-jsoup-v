/**
 * Finds the first Element that matches the provided query. If the parsed Document does not already have a match, the
 * input will be parsed until the first match is ready for stream emission, or the input is completely read.
 * <p>By providing a compiled evaluator vs a CSS selector, this method may be more efficient when executing the same
 * query against multiple documents.</p>
 * @param eval the {@link org.jsoup.select.Selector} evaluator.
 * @return the first matching {@link Element}, or {@code null} if there's no match
 * @throws IOException if an I/O error occurs
 * @see Selector#evaluatorOf(String css)
 */
public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    final Document doc = document();

    // a ready match can be returned without advancing the iterator
    Element first = doc.selectFirst(eval);
    if (first != null && isPending(first)) {
        if (!awaitReady(first)) return null;
        first = doc.selectFirst(eval);
    }
    if (first != null && !isPending(first)) return first;

    // use the iterator for linear progress
    Element emitted = selectNext(eval);
    if (emitted == null) {
        if (!treeBuilder.isComplete()) return null;
        return doc.selectFirst(eval);
    }

    // reconcile the iterator's child-first emission order with document order
    while ((first = doc.selectFirst(eval)) != null && isPending(first)) {
        if (!awaitReady(first)) return null;
    }
    return first != null ? first : emitted;
}

private boolean isPending(Element element) {
    // the document is pending until EOF; other pending elements are open or explicitly deferred
    return !treeBuilder.isComplete() &&
        (element == treeBuilder.doc || treeBuilder.isOpen(element) || deferredEls.contains(element));
}

private boolean awaitReady(Element element) throws IOException {
    try {
        while (isPending(element) && !stopped) {
            if (!hasNext()) break;
            if (isPending(element)) next(); // hasNext may have buffered the target itself
        }
        return !isPending(element);
    } catch (UncheckedIOException e) {
        // preserve the checked I/O contract when iterator advancement reads input
        throw e.getCause();
    }
}

// Iterator Interface:
/**
 * {@inheritDoc}
 * @throws UncheckedIOException if the underlying Reader errors during a read
 */
@Override public boolean hasNext() {
    maybeFindNext();
    return next != null;
}

// NodeVisitor Interface:
@Override public void head(Node node, int depth) {
    if (node instanceof Element) {
        Element prev = node.previousElementSibling();
        // We prefer to wait until an element has a next sibling before emitting it; otherwise, get it in tail
        if (prev != null) {
            queueForEmission(prev);
            if (tail == prev) tail = null; // queueing marks it ready
        }
    }
}

@Override public void tail(Node node, int depth) {
    if (node instanceof Element) {
        tail = (Element) node; // kept for final hit
        if (!isReady(tail)) deferredEls.add(tail);
        Element lastChild = tail.lastElementChild(); // won't get a nextsib, so emit that:
        if (lastChild != null) queueForEmission(lastChild);
        if (tail == treeBuilder.doc) deferredEls.clear(); // completed document makes stale recovery state irrelevant
    }
}

private void maybeFindNext() {
    if (stopped || next != null) return;

    // drain the current queue before stepping to get more
    if (!emitQueue.isEmpty()) {
        next = emitQueue.remove();
        return;
    }

    // step the parser, which will hit the node listeners to add to the queue:
    while (treeBuilder.stepParser()) {
        if (!emitQueue.isEmpty()) {
            next = emitQueue.remove();
            return;
        }
    }
    close();

    // send the final element out:
    if (tail != null) {
        deferredEls.remove(tail);
        next = tail;
        tail = null;
    }
}