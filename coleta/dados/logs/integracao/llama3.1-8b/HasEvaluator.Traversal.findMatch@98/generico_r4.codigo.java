/**
 * Searches the children, descendants, or following siblings needed by a {@code :has()} query.
 * For example, {@code :has(> a)} checks children, while {@code :has(+ div span)} checks the next sibling and its descendants.
 */
static final class Traversal {
    // ...

    /**
     * Finds a match for the given evaluator and subject in the given context, starting from the given node.
     *
     * @param context The context to search in.
     * @param subject The subject to search for.
     * @param start The node to start searching from.
     * @param nodes The node iterator to use, or null if not using.
     * @return True if a match is found, false otherwise.
     */
    boolean findMatch(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes) {
        return findMatchImpl(context, subject, start, nodes, false);
    }

    /**
     * Finds a match for the given evaluator and subject in the given context, starting from the given node.
     * If the start node is the subject itself, the search starts from the next sibling.
     *
     * @param context The context to search in.
     * @param subject The subject to search for.
     * @param start The node to start searching from.
     * @param nodes The node iterator to use, or null if not using.
     * @param excludeSubject True if the search should exclude the subject node.
     * @return True if a match is found, false otherwise.
     */
    boolean findMatchImpl(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes, boolean excludeSubject) {
        for (; start != null; start = next(start)) {
            if (nodes != null) {
                nodes.restart(start);
                if (excludeSubject) nodes.next(); // search the whole tree, excluding the subject
            }
            do {
                Node candidate = nodes != null ? nodes.next() : start;
                if (evaluator.matches(context, candidate, subject)) return true;
            } while (nodes != null && nodes.hasNext());
        }
        return false;
    }

    // ...
}