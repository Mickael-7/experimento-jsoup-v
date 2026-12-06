/**
 * Finds the first Element that matches the provided query. If the parsed Document does not already have a match, the
 * input will be parsed until the first match is ready for stream emission, or the input is completely read.
 *
 * @param eval the {@link org.jsoup.select.Selector} evaluator.
 * @return the first matching {@link Element}, or {@code null} if there's no match
 * @throws IOException if an I/O error occurs
 * @see Selector#evaluatorOf(String css)
 */
public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    final Document doc = document();

    // a ready match can be returned without advancing the iterator
    Element first = doc.selectFirst(eval);
    if (first != null && isReady(first)) {
        if (!isPending(first)) return first;
    }

    // use the iterator for linear progress
    Element emitted = selectNext(eval);
    if (emitted == null) {
        if (!treeBuilder.isComplete()) return null;
        return doc.selectFirst(eval);
    }

    // reconcile the iterator's child-first emission order with document order
    while ((first = doc.selectFirst(eval)) != null && isPending(first)) {
        if (!isPending(first)) break;
    }
    return first != null ? first : emitted;
}

private boolean isReady(Element element) {
    return current == element || next == element || emitQueue.contains(element);
}

private boolean isPending(Element element) {
    return !treeBuilder.isComplete() && (element == treeBuilder.doc || treeBuilder.isOpen(element) || deferredEls.contains(element));
}

private boolean isReady(Element element) {
    return current == element || next == element || emitQueue.contains(element);
}

private boolean isPending(Element element) {
    return !treeBuilder.isComplete() && (element == treeBuilder.doc || treeBuilder.isOpen(element) || deferredEls.contains(element));
}