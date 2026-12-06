private boolean evaluateImmediateParentMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && node == root) return false; // cannot match as the second eval (first parent test) would be above the root

    for (int i = evaluators.size() -1; i >= 0; --i) {
        if (node == null)
            return false;
        Evaluator eval = evaluators.get(i);
        boolean matches = anchor != null && node instanceof LeafNode ?
            eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
        if (!matches)
            return false;
        if (i > 0) {
            if (anchor != null && !web && node == root) return false;
            node = node.parent();
        }
    }
    return true;
}

private boolean evaluateParentMatch(Element root, Node node, @Nullable Element anchor) {
    for (Node parent = node.parent(); parent != null; parent = parent.parent()) {
        if (memoMatches(root, parent, anchor))
            return true;
        if (!web && parent == root)
            break;
    }
    return false;
}

@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (evaluators.size() == 1) {
        // se apenas um avaliador, então é uma sequência de ancestrais
        return evaluateParentMatch(root, node, anchor);
    } else {
        // se mais de um avaliador, então é uma sequência de ancestrais imediatos
        return evaluateImmediateParentMatch(root, node, anchor);
    }
}

private boolean evaluateParentMatch(Element root, Node node, @Nullable Element anchor) {
    if (web && node == root) return false;
    Node parent = node.parent();
    while (parent != null) {
        if (memoMatches(root, parent, anchor))
            return true;
        parent = parent.parent();
    }
    return false;
}

private boolean evaluateImmediateParentMatch(Element root, Node node, @Nullable Element anchor) {
    if (web && node == root) return false;
    for (int i = evaluators.size() -1; i >= 0; --i) {
        if (node == null)
            return false;
        Evaluator eval = evaluators.get(i);
        boolean matches = anchor != null && node instanceof LeafNode ?
            eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
        if (!matches)
            return false;
        if (i > 0) {
            node = node.parent();
        }
    }
    return true;
}

@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (evaluators.size() == 1) {
        return isSingleEvaluator(root, node, anchor);
    } else {
        return isMultipleEvaluators(root, node, anchor);
    }
}

private boolean isSingleEvaluator(Element root, Node node, @Nullable Element anchor) {
    return evaluateParentMatch(root, node, anchor);
}

private boolean isMultipleEvaluators(Element root, Node node, @Nullable Element anchor) {
    return evaluateImmediateParentMatch(root, node, anchor);
}