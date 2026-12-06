@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && node == root)
        return false; // cannot match as the second eval (first parent test) would be above the root

    int evaluatorIndex = evaluators.size() - 1;
    for (Evaluator eval : evaluators) {
        boolean matches;
        if (anchor != null && node instanceof LeafNode) {
            matches = eval.matchesRelative(root, node, anchor);
        } else {
            matches = eval.matches(root, node, anchor);
        }
        if (!matches) {
            return false;
        }
        if (evaluatorIndex > 0) {
            node = node.parent();
            evaluatorIndex--;
        }
    }
    return true;
}