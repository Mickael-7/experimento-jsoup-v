/**
 * Run a depth-first controllable traversal of the root and all of its descendants.
 * @param filter NodeFilter visitor.
 * @param root the root node point to traverse.
 * @return The filter result of the root node, or {@link FilterResult#STOP}.

 * @see NodeFilter
 */
public static FilterResult filter(NodeFilter filter, Node root) {
    return traverse(filter, root, 0);
}

private static FilterResult traverse(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    if (result == FilterResult.STOP)
        return result;
    if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
        return traverse(filter, node.childNode(0), depth + 1);
    }
    return traverseTail(filter, node, depth);
}

private static FilterResult traverseTail(NodeFilter filter, Node node, int depth) {
    FilterResult result = FilterResult.CONTINUE;
    while (true) {
        assert node != null; // depth > 0, so has parent
        if (!(node.nextSibling() == null && depth > 0)) break;
        result = filter.tail(node, depth);
        if (result == FilterResult.STOP)
            return result;
        Node prev = node; // In case we need to remove it below.
        node = node.parentNode();
        depth--;
        if (result == FilterResult.REMOVE)
            prev.remove(); // Remove AFTER finding parent.
        result = FilterResult.CONTINUE; // Parent was not pruned.
    }
    return traverseTailOrSibling(filter, node, depth);
}

private static FilterResult traverseTailOrSibling(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.tail(node, depth);
    if (result == FilterResult.STOP)
        return result;
    if (node == root)
        return result;
    Node prev = node; // In case we need to remove it below.
    node = node.nextSibling();
    if (result == FilterResult.REMOVE)
        prev.remove(); // Remove AFTER finding sibling.
    return result;
}