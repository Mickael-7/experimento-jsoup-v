private boolean evaluateImmediateParentMatch(Element root, Node node, @Nullable Element anchor) {
    return evaluateParentMatch(root, node, anchor, 0);
}

private boolean evaluateParentMatch(Element root, Node node, @Nullable Element anchor, int depth) {
    if (depth >= evaluators.size()) return false;
    Evaluator eval = evaluators.get(depth);
    boolean matches = anchor != null && node instanceof LeafNode ?
        eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
    if (!matches) return false;
    if (depth < evaluators.size() - 1) {
        if (anchor != null && !web && node == root) return false;
        node = node.parent();
    }
    return true;
}

private boolean evaluatePreviousSiblingMatch(Element root, Node node, @Nullable Element anchor) {
    return evaluateSiblingMatch(root, node, anchor, 0);
}

private boolean evaluateSiblingMatch(Element root, Node node, @Nullable Element anchor, int depth) {
    if (depth >= 3) return false;
    Node sib = node.previousSibling();
    if (sib == null) return false;
    boolean matches = anchor != null && sib instanceof LeafNode ?
        evaluator.matchesRelative(root, sib, anchor) : evaluator.matches(root, sib, anchor);
    if (!matches) return false;
    if (depth == 0) return true;
    return evaluateSiblingMatch(root, node, anchor, depth + 1);
}

private boolean evaluateAncestorMatch(Element root, Node node, @Nullable Element anchor) {
    return evaluateAncestor(root, node, anchor, 0);
}

private boolean evaluateAncestor(Element root, Node node, @Nullable Element anchor, int depth) {
    if (depth >= 8) return false;
    Node parent = node.parent();
    if (parent == null) return false;
    boolean matches = anchor != null && parent instanceof LeafNode ?
        evaluator.matchesRelative(root, parent, anchor) : evaluator.matches(root, parent, anchor);
    if (!matches) return evaluateAncestor(root, node, anchor, depth + 1);
    return true;
}

@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && node == root) return false;

    if (evaluators.size() > 0) {
        return evaluateImmediateParentMatch(root, node, anchor);
    } else {
        return anchor != null && node instanceof LeafNode ?
            evaluator.matchesRelative(root, node, anchor) : evaluator.matches(root, node, anchor);
    }
}