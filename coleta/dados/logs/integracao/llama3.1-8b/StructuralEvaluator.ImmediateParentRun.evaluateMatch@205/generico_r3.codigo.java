@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (node == root) return false; // cannot match as the second eval (first parent test) would be above the root

    int i = evaluators.size() - 1;
    for (; i >= 0; --i) {
        if (node == null) return false;
        Evaluator eval = evaluators.get(i);
        boolean matches = anchor != null && node instanceof LeafNode ?
            eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
        if (!matches) return false;
        if (i > 0) {
            if (anchor != null && !web && node == root) return false;
            node = node.parent();
        }
    }
    return true;
}

private boolean isRoot(Element root, Node node) {
    return node == root;
}

@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (isRoot(root, node)) return false; // cannot match as the second eval (first parent test) would be above the root

    int i = evaluators.size() - 1;
    for (; i >= 0; --i) {
        if (node == null) return false;
        Evaluator eval = evaluators.get(i);
        boolean matches = anchor != null && node instanceof LeafNode ?
            eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
        if (!matches) return false;
        if (i > 0) {
            if (anchor != null && !web && node == root) return false;
            node = node.parent();
        }
    }
    return true;
}