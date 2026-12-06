private static FilterResult traverse(Node node, NodeFilter filter, int depth) {
    FilterResult result = filter.head(node, depth);
    if (result == FilterResult.STOP)
        return result;
    if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
        node = node.childNode(0);
        ++depth;
        return traverse(node, filter, depth);
    }
    while (true) {
        assert node != null; // depth > 0, so has parent
        if (!(node.nextSibling() == null && depth > 0)) break;
        if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
            result = filter.tail(node, depth);
            if (result == FilterResult.STOP)
                return result;
        }
        Node prev = node; // In case we need to remove it below.
        node = node.parentNode();
        depth--;
        if (result == FilterResult.REMOVE)
            prev.remove(); // Remove AFTER finding parent.
        result = FilterResult.CONTINUE; // Parent was not pruned.
    }
    if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
        result = filter.tail(node, depth);
        if (result == FilterResult.STOP)
            return result;
    }
    if (node == null)
        return FilterResult.CONTINUE;
    Node prev = node; // In case we need to remove it below.
    node = node.nextSibling();
    if (result == FilterResult.REMOVE)
        prev.remove(); // Remove AFTER finding sibling.
    return result;
}

public static FilterResult filter(NodeFilter filter, Node root) {
    Validate.notNull(filter);
    Validate.notNull(root);
    return traverse(root, filter, 0);
}