private Element selectFirst(Evaluator eval) throws IOException {
    final Document doc = document();

    // a ready match can be returned without advancing the iterator
    Element first = doc.selectFirst(eval);
    if (first != null && it.isPending(first)) {
        if (!it.awaitReady(first)) return null;
        first = doc.selectFirst(eval);
    }
    if (first != null && !it.isPending(first)) return first;

    // use the iterator for linear progress
    Element emitted = selectNext(eval);
    if (emitted == null) {
        if (!treeBuilder.isComplete()) return null;
        return doc.selectFirst(eval);
    }

    // reconcile the iterator's child-first emission order with document order
    while ((first = doc.selectFirst(eval)) != null && it.isPending(first)) {
        if (!it.awaitReady(first)) return null;
    }
    return first != null ? first : emitted;
}

private Element selectNext(Evaluator eval) throws IOException {
    try {
        final Document doc = document(); // validates the parse was initialized, keeps stack trace out of stream
        return EvaluatorInternals.stream(eval, doc, stream())
            .findFirst()
            .orElse(null);
    } catch (UncheckedIOException e) {
        // Reader threw an IO exception emitted via Iterator's next()
        throw e.getCause();
    }
}

private Stream<Element> stream() {
    return StreamSupport.stream(
        Spliterators.spliteratorUnknownSize(
            it, Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.ORDERED),
        false);
}

private Document document() {
    Validate.notNull(document, "Must run parse() before calling.");
    return document;
}

private Element selectFirst(String query) throws IOException {
    return selectFirst(Selector.evaluatorOf(query));
}

private Element selectNext(String query) throws IOException {
    return selectNext(Selector.evaluatorOf(query));
}

private Element expectFirst(String query) throws IOException {
    return Validate.expectNotNull(
        selectFirst(query),
        "No elements matched the query '%s' in the document."
        , query
    );
}

private Element expectNext(String query) throws IOException {
    return Validate.expectNotNull(
        selectNext(query),
        "No elements matched the query '%s' in the document."
        , query
    );
}