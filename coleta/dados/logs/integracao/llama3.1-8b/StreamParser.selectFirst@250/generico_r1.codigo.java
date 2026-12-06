public @Nullable Element selectFirst(Evaluator eval) throws IOException {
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

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    final Document doc = document();
    if (doc == null) {
        throw new IllegalStateException("Must run parse() before calling selectFirst() or selectNext()");
    }
    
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

private @Nullable Element selectNext(Evaluator eval) throws IOException {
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

private @Nullable Element selectNext(Evaluator eval) throws IOException {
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

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

private @Nullable Element selectFirst(Evaluator eval, boolean throwOnNoMatch) throws IOException {
    final Document doc = document();
    if (doc == null) {
        throw new IllegalStateException("Must run parse() before calling selectFirst() or selectNext()");
    }
    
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

private @Nullable Element selectNext(Evaluator eval) throws IOException {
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

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

private @Nullable Element selectFirst(Evaluator eval, boolean throwOnNoMatch) throws IOException {
    final Document doc = document();
    if (doc == null) {
        throw new IllegalStateException("Must run parse() before calling selectFirst() or selectNext()");
    }
    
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

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

private @Nullable Element selectFirst(Evaluator eval, boolean throwOnNoMatch) throws IOException {
    final Document doc = document();
    if (doc == null) {
        throw new IllegalStateException("Must run parse() before calling selectFirst() or selectNext()");
    }
    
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

private @Nullable Element selectNext(Evaluator eval) throws IOException {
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

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

public @Nullable Element selectFirst(Evaluator eval) throws IOException {
    return selectFirst(eval, false);
}

private @Nullable Element selectFirst(Evaluator eval, boolean throwOnNoMatch) throws IOException {
    final Document doc = document();
    if (doc == null) {
        throw new IllegalStateException("Must run parse() before calling selectFirst() or selectNext()");
    }
    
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