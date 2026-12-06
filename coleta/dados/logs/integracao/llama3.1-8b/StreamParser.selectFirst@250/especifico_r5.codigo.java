private @Nullable Element selectFirst(Evaluator eval) throws IOException {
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

private @Nullable Element selectFirst(Evaluator eval) throws IOException {
    // a ready match can be returned without advancing the iterator
    Element first = selectFirstReady(eval);
    if (first != null && !it.isPending(first)) return first;

    // use the iterator for linear progress
    Element emitted = selectNext(eval);
    if (emitted == null) {
        if (!treeBuilder.isComplete()) return null;
        return selectFirstReady(eval);
    }

    // reconcile the iterator's child-first emission order with document order
    while ((first = selectFirstReady(eval)) != null && it.isPending(first)) {
        if (!it.awaitReady(first)) return null;
    }
    return first != null ? first : emitted;
}

private @Nullable Element selectFirstReady(Evaluator eval) {
    final Document doc = document();
    return doc.selectFirst(eval);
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
    final Document doc = document();
    return selectNextReady(eval) != null ? selectNextReady(eval) : selectFirstReady(eval);
}

private @Nullable Element selectNextReady(Evaluator eval) {
    final Document doc = document();
    return EvaluatorInternals.stream(eval, doc, stream())
        .findFirst()
        .orElse(null);
}

public interface DocumentParser {
    @Nullable Element selectFirstReady(Evaluator eval);
    @Nullable Element selectNextReady(Evaluator eval);
}

public class DefaultDocumentParser implements DocumentParser {
    @Override
    public @Nullable Element selectFirstReady(Evaluator eval) {
        final Document doc = document();
        return doc.selectFirst(eval);
    }

    @Override
    public @Nullable Element selectNextReady(Evaluator eval) {
        final Document doc = document();
        return EvaluatorInternals.stream(eval, doc, stream())
            .findFirst()
            .orElse(null);
    }
}

public class StreamParser implements Closeable {
    // ...

    private final DocumentParser parser = new DefaultDocumentParser();

    public @Nullable Element selectFirst(Evaluator eval) throws IOException {
        // ...

        // use the iterator for linear progress
        Element emitted = selectNext(eval);
        if (emitted == null) {
            if (!treeBuilder.isComplete()) return null;
            return selectFirstReady(eval);
        }

        // ...
    }

    public @Nullable Element selectNext(Evaluator eval) throws IOException {
        // ...

        final Document doc = document();
        return selectNextReady(eval) != null ? selectNextReady(eval) : selectFirstReady(eval);
    }

    private @Nullable Element selectFirstReady(Evaluator eval) {
        return parser.selectFirstReady(eval);
    }

    private @Nullable Element selectNextReady(Evaluator eval) {
        return parser.selectNextReady(eval);
    }
}