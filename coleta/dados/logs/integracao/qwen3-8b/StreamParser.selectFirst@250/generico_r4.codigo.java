public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return findFirstElement(eval, false);
}

public @Nullable Element selectNext(Evaluator eval) throws IOException {
    return findFirstElement(eval, true);
}

private @Nullable Element findFirstElement(Evaluator eval, boolean next) throws IOException {
    final Document doc = document();

    // Check if there's an already emitted element that matches
    Element first = doc.selectFirst(eval);
    if (first != null && it.isPending(first)) {
        if (!it.awaitReady(first)) return null;
        first = doc.selectFirst(eval);
    }
    if (first != null && !it.isPending(first)) return first;

    // If we're looking for the next element, start from the current position
    if (next) {
        return findNextElement(eval);
    }

    // Otherwise, use the iterator to find the first element
    Element emitted = findNextElement(eval);
    if (emitted == null) {
        if (!treeBuilder.isComplete()) return null;
        return doc.selectFirst(eval);
    }

    // Reconcile the iterator's child-first emission order with document order
    while ((first = doc.selectFirst(eval)) != null && it.isPending(first)) {
        if (!it.awaitReady(first)) return null;
    }
    return first != null ? first : emitted;
}

private @Nullable Element findNextElement(Evaluator eval) throws IOException {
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