/**
 * Holds a list of evaluators for one > two > three immediate parent matches, and the final direct evaluator under
 * test. To match, these are effectively ANDed together, starting from the last, matching up to the first.
 */
static class ImmediateParentRun extends StructuralEvaluator {
    // ...

    private boolean evaluateSingleMatch(Element root, Node node, @Nullable Element anchor, Evaluator eval) {
        if (!web && node == root)
            return false; // cannot match as the second eval (first parent test) would be above the root

        boolean matches = anchor != null && node instanceof LeafNode ?
            eval.matchesRelative(root, node, anchor) : eval.matches(root, node, anchor);
        return matches;
    }

    private boolean evaluateParentMatches(Element root, Node node, @Nullable Element anchor, int i) {
        if (node == null)
            return false;

        Evaluator eval = evaluators.get(i);
        boolean matches = evaluateSingleMatch(root, node, anchor, eval);
        if (matches) {
            if (i > 0) {
                if (anchor != null && !web && node == root) return false;
                node = node.parent();
                return evaluateParentMatches(root, node, anchor, i - 1);
            } else {
                return true;
            }
        }

        return false;
    }

    @Override boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
        if (!web && node == root)
            return false; // cannot match as the second eval (first parent test) would be above the root

        for (int i = evaluators.size() -1; i >= 0; --i) {
            if (node == null)
                return false;
            boolean matches = evaluateParentMatches(root, node, anchor, i);
            if (!matches)
                return false;
        }
        return true;
    }
}