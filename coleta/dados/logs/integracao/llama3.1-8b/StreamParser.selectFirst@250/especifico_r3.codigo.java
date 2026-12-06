public Element selectFirst(Evaluator eval) throws IOException {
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

private boolean isPending(Element element) {
    // the document is pending until EOF; other pending elements are open or explicitly deferred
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

private void queueForEmission(Element element) {
    deferredEls.remove(element);
    emitQueue.add(element);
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

public Element selectFirst(Evaluator eval) throws IOException {
    return selectNext(eval, false);
}

public Element selectNext(Evaluator eval) throws IOException {
    return selectNext(eval, true);
}

private Element selectNext(Evaluator eval, boolean advance) throws IOException {
    try {
        final Document doc = document(); // validates the parse was initialized, keeps stack trace out of stream
        return EvaluatorInternals.stream(eval, doc, stream())
            .filter(emitted -> {
                if (it.isPending(emitted)) {
                    if (!it.awaitReady(emitted)) return true;
                    emitted = doc.selectFirst(eval);
                }
                return emitted == null;
            })
            .findFirst()
            .orElse(null);
    } catch (UncheckedIOException e) {
        // Reader threw an IO exception emitted via Iterator's next()
        throw e.getCause();
    }
}

private boolean isPending(Element element) {
    // the document is pending until EOF; other pending elements are open or explicitly deferred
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

private void queueForEmission(Element element) {
    deferredEls.remove(element);
    emitQueue.add(element);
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

private Element selectNext(Evaluator eval) throws IOException {
    try {
        final Document doc = document(); // validates the parse was initialized, keeps stack trace out of stream
        return EvaluatorInternals.stream(eval, doc, stream())
            .filter(emitted -> {
                if (it.isPending(emitted)) {
                    if (!it.awaitReady(emitted)) return true;
                    emitted = doc.selectFirst(eval);
                }
                return emitted == null;
            })
            .findFirst()
            .orElse(null);
    } catch (UncheckedIOException e) {
        // Reader threw an IO exception emitted via Iterator's next()
        throw e.getCause();
    }
}

private boolean isPending(Element element) {
    // the document is pending until EOF; other pending elements are open or explicitly deferred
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

private void queueForEmission(Element element) {
    deferredEls.remove(element);
    emitQueue.add(element);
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

private Element selectNext(Evaluator eval) throws IOException {
    try {
        final Document doc = document(); // validates the parse was initialized, keeps stack trace out of stream
        return EvaluatorInternals.stream(eval, doc, stream())
            .filter(emitted -> {
                if (it.isPending(emitted)) {
                    if (!it.awaitReady(emitted)) return true;
                    emitted = doc.selectFirst(eval);
                }
                return emitted == null;
            })
            .findFirst()
            .orElse(null);
    } catch (UncheckedIOException e) {
        // Reader threw an IO exception emitted via Iterator's next()
        throw e.getCause();
    }
}