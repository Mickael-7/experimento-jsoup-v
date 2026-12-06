private Element selectFirstInternal(Evaluator eval) throws IOException {
    Document doc = document();
    if (doc.selectFirst(eval) != null && isReady(doc.selectFirst(eval))) {
        return doc.selectFirst(eval);
    }
    return selectNextInternal(eval);
}

private Element selectNextInternal(Evaluator eval) throws IOException {
    try {
        return EvaluatorInternals.stream(eval, document(), stream())
            .findFirst()
            .orElse(null);
    } catch (UncheckedIOException e) {
        // Reader threw an IO exception emitted via Iterator's next()
        throw e.getCause();
    }
}

private Element selectFirst(Evaluator eval) throws IOException {
    return selectFirstInternal(eval);
}