/**
 * Evaluates a match for an element in the context of its immediate parent run.
 */
static class ImmediateParentRun extends StructuralEvaluator {
    final ArrayList<Evaluator> evaluators = new ArrayList<>();
    int cost = 2;

    public ImmediateParentRun(Evaluator evaluator) {
        super(evaluator);
        evaluators.add(evaluator);
        cost += evaluator.cost();
    }

    void add(Evaluator evaluator) {
        evaluators.add(evaluator);
        cost += evaluator.cost();
        wantsNodes |= evaluator.wantsNodes();
    }

    /**
     * Evaluates the match for the given element, node and anchor.
     *
     * @param root        the root element
     * @param element     the element to match
     * @param anchor      the anchor element
     * @return true if the element matches, false otherwise
     */
    @Override
    boolean evaluateMatch(Element root, Node node, @Nullable Element anchor) {
        if (!web && node == root) {
            return false; // cannot match as the second eval (first parent test) would be above the root
        }

        Node currentNode = node;
        for (int i = evaluators.size() - 1; i >= 0; --i) {
            Evaluator eval = evaluators.get(i);
            boolean matches;
            if (anchor != null && node instanceof LeafNode) {
                matches = eval.matchesRelative(root, node, anchor);
            } else {
                matches = eval.matches(root, node, anchor);
            }
            if (!matches) {
                return false;
            }
            if (i > 0) {
                if (anchor != null && !web && node == root) {
                    return false;
                }
                currentNode = currentNode.parent();
            }
        }
        return true;
    }

    // ... (rest of the class remains the same)
}