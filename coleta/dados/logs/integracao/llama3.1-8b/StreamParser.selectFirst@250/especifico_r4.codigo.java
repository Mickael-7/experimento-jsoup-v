// ...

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
    Document doc = document();
    EvaluatorInternals.Matcher matcher = EvaluatorInternals.Matcher.create(eval, doc);

    // a ready match can be returned without advancing the iterator
    Element first = matcher.find();
    if (first != null && it.isPending(first)) {
        if (!it.awaitReady(first)) return null;
        first = matcher.find();
    }
    if (first != null && !it.isPending(first)) return first;

    // use the iterator for linear progress
    Element emitted = selectNext(eval);
    if (emitted == null) {
        if (!treeBuilder.isComplete()) return null;
        return matcher.find();
    }

    // reconcile the iterator's child-first emission order with document order
    while ((first = matcher.find()) != null && it.isPending(first)) {
        if (!it.awaitReady(first)) return null;
    }
    return first != null ? first : emitted;
}

/**
 * Finds the next Element that matches the provided query. The input will be parsed until the next match is found, or
 * the input is completely read.
 *
 * @param eval the {@link org.jsoup.select.Selector} evaluator.
 * @return the next matching {@link Element}, or {@code null} if there's no match
 * @throws IOException if an I/O error occurs
 * @see Selector#evaluatorOf(String css)
 */
public @Nullable Element selectNext(Evaluator eval) throws IOException {
    try {
        Document doc = document(); // validates the parse was initialized, keeps stack trace out of stream
        return EvaluatorInternals.Matcher.create(eval, doc).findFirst().orElse(null);
    } catch (UncheckedIOException e) {
        // Reader threw an IO exception emitted via Iterator's next()
        throw e.getCause();
    }
}

private class ElementIterator implements Iterator<Element>, NodeVisitor {
    // ...

    private EvaluatorInternals.Matcher matcher;

    void reset() {
        emitQueue.clear();
        deferredEls.clear();
        current = next = tail = null;
        stopped = false;
        matcher = null;
    }

    // ...

    // NodeVisitor Interface:
    @Override
    public void head(Node node, int depth) {
        if (node instanceof Element) {
            if (matcher == null) {
                matcher = EvaluatorInternals.Matcher.create(eval, node.getOwnerDocument());
            }
            if (matcher.matches(node)) {
                queueForEmission(node);
            }
        }
    }

    @Override
    public void tail(Node node, int depth) {
        if (node instanceof Element) {
            if (matcher == null) {
                matcher = EvaluatorInternals.Matcher.create(eval, node.getOwnerDocument());
            }
            if (matcher.matches(node)) {
                queueForEmission(node);
            }
        }
    }
}

// ...