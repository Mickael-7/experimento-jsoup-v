private static FilterResult visitHead(Node node, int depth, NodeFilter filter) {
    FilterResult result = filter.head(node, depth);
    if (result == FilterResult.STOP) {
        return result;
    }
    if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
        node = node.childNode(0);
        ++depth;
        return FilterResult.CONTINUE;
    }
    return FilterResult.CONTINUE;
}

private static FilterResult visitTail(Node node, int depth, NodeFilter filter) {
    FilterResult result = filter.tail(node, depth);
    if (result == FilterResult.STOP) {
        return result;
    }
    return FilterResult.CONTINUE;
}

private static FilterResult traverse(Node node, int depth, NodeFilter filter, Node root) {
    if (node == null) {
        return FilterResult.CONTINUE;
    }
    if (node == root) {
        return filter.head(node, depth);
    }
    FilterResult result = visitHead(node, depth, filter);
    if (result == FilterResult.STOP) {
        return result;
    }
    if (result == FilterResult.REMOVE) {
        node.remove();
    }
    return traverse(node.parentNode(), depth - 1, filter, root);
}

private static FilterResult filter(NodeFilter filter, Node root) {
    return traverse(root, 0, filter, root);
}