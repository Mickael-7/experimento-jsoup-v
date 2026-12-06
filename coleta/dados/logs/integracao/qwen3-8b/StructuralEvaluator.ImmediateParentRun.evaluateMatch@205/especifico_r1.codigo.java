@Override
boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
    if (!web && node == root) {
        return false;
    }

    Node current = node;
    for (int i = evaluators.size() - 1; i >= 0; --i) {
        if (current == null) {
            return false;
        }

        Evaluator evaluator = evaluators.get(i);
        boolean matches = anchor != null && current instanceof LeafNode
                ? evaluator.matchesRelative(root, current, anchor)
                : evaluator.matches(root, current, anchor);

        if (!matches) {
            return false;
        }

        if (i > 0) {
            if (anchor != null && !web && current == root) {
                return false;
            }
            current = current.parent();
        }
    }

    return true;
}