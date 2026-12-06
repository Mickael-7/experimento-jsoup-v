private boolean evaluateParentMatch(Element root, Node node, @Nullable Element anchor) {
    return memoMatches(root, node, anchor);
}

private boolean evaluateSiblingMatch(Element root, Node node, @Nullable Element anchor) {
    if (node == null) return false;
    Evaluator eval = evaluators.get(0);
    boolean matches = anchor != null && node instanceof LeafNode ?
            eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
    if (!matches) return false;
    node = node.parent();
    return evaluateParentMatch(root, node, anchor);
}

private boolean evaluateImmediateSiblingMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && root == node) return false;
    Node prev = wantsNodes ? node.previousSibling() : node.previousElementSibling();
    return prev != null && evaluateParentMatch(root, prev, anchor);
}

private boolean evaluatePreviousSiblingMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && root == node) return false;
    Node sib = node.firstSibling();
    while (sib != null) {
        if (sib == node) break;
        if (evaluateParentMatch(root, sib, anchor)) return true;
        sib = sib.nextSibling();
    }
    return false;
}

@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (node == null) return false;
    if (!web && root == node) return false;

    for (int i = evaluators.size() - 1; i >= 0; --i) {
        Evaluator eval = evaluators.get(i);
        boolean matches = evaluateImmediateSiblingMatch(root, node, anchor);
        if (matches) return true;
        if (i > 0) {
            node = node.parent();
            matches = anchor != null && node instanceof LeafNode ?
                    eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
            if (!matches) return false;
        }
    }
    return true;
}