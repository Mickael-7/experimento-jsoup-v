/**
 * Finds the first Element that matches the provided query. If the parsed Document does not already have a match, the
 * input will be parsed until the first match is ready for stream emission, or the input is completely read.
 *
 * @param eval the {@link org.jsoup.select.Selector} evaluator.
 * @return the first matching {@link Element}, or {@code null} if there's no match
 * @throws IOException if an I/O error occurs
 */
public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    if (document() == null) {
        throw new IllegalStateException("Must run parse() before calling.");
    }

    Element first = document().selectFirst(eval);
    if (first != null && isPending(first)) {
        if (!awaitReady(first)) return null;
        first = document().selectFirst(eval);
    }
    if (first != null && !isPending(first)) return first;

    // use the iterator for linear progress
    Element emitted = selectNext(eval);
    if (emitted == null) {
        if (!treeBuilder.isComplete()) return null;
        return document().selectFirst(eval);
    }

    // reconcile the iterator's child-first emission order with document order
    while ((first = document().selectFirst(eval)) != null && isPending(first)) {
        if (!awaitReady(first)) return null;
    }
    return first != null ? first : emitted;
}

// NodeVisitor Interface:
@Override
public void head(Node node, int depth) {
    if (node instanceof Element) {
        Element prev = node.previousElementSibling();
        if (prev != null) {
            queueForEmission(prev);
            if (tail == prev) tail = null; // queueing marks it ready
        }
    }
}

@Override
public void tail(Node node, int depth) {
    if (node instanceof Element) {
        tail = (Element) node; // kept for final hit
        if (!isReady(tail)) deferredEls.add(tail);
        Element lastChild = tail.lastElementChild(); // won't get a nextsib, so emit that:
        if (lastChild != null) queueForEmission(lastChild);
        if (tail == treeBuilder.doc) deferredEls.clear(); // completed document makes stale recovery state irrelevant
    }
}

private boolean isPending(Element element) {
    return !treeBuilder.isComplete() &&
        (element == treeBuilder.doc || treeBuilder.isOpen(element) || deferredEls.contains(element));
}

private boolean isReady(Element element) {
    return current == element || next == element || emitQueue.contains(element);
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