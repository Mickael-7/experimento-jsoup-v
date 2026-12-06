private boolean evaluateNextEvaluator(Element root, Node node, @Nullable Element anchor, Evaluator evaluator) {
    if (node == null) return false;
    return anchor != null && node instanceof LeafNode ?
        evaluator.matchesRelative(root, node, anchor) : evaluator.matches(root, node, anchor);
}

private boolean evaluatePreviousNode(Element root, Node node, @Nullable Element anchor) {
    if (!web && root == node) return false;

    Node prev = wantsNodes ? node.previousSibling() : node.previousElementSibling();
    return prev != null && memoMatches(root, prev, anchor);
}

private boolean evaluateParentNode(Element root, Node node, @Nullable Element anchor) {
    if (!web && root == node) return false;

    Node parent = node.parent();
    return parent != null && memoMatches(root, parent, anchor);
}

private boolean evaluatePreviousSibling(Element root, Node node, @Nullable Element anchor) {
    if (!web && root == node) return false;

    for (Node sib = node.firstSibling(); sib != null; sib = sib.nextSibling()) {
        if (sib == node) break;
        if (memoMatches(root, sib, anchor)) return true;
    }

    return false;
}

private boolean evaluateImmediateParent(Element root, Node node, @Nullable Element anchor, Evaluator evaluator) {
    if (node == null) return false;
    return anchor != null && node instanceof LeafNode ?
        evaluator.matchesRelative(root, node, anchor) : evaluator.matches(root, node, anchor);
}

@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && node == root) return false; // cannot match as the second eval (first parent test) would be above the root

    for (int i = evaluators.size() -1; i >= 0; --i) {
        Evaluator eval = evaluators.get(i);
        if (i == evaluators.size() - 1) {
            boolean matches = evaluateImmediateParent(root, node, anchor, eval);
            if (!matches) return false;
            if (i > 0) {
                if (anchor != null && !web && node == root) return false;
                node = node.parent();
            }
        } else {
            boolean matches = evaluateNextEvaluator(root, node, anchor, eval);
            if (!matches) return false;
            if (i > 0) {
                node = node.parent();
                if (anchor != null && !web && node == root) return false;
            }
        }
    }
    return true;
}