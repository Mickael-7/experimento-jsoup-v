private static FilterResult traverseNode(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    if (result == FilterResult.STOP)
        return result;
    if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
        return traverseNode(filter, node.childNode(0), ++depth);
    }
    return FilterResult.CONTINUE;
}

private static FilterResult traverseNode(NodeFilter filter, Node node, int depth, boolean tail) {
    FilterResult result = tail ? filter.tail(node, depth) : filter.head(node, depth);
    if (result == FilterResult.STOP)
        return result;
    if (result == FilterResult.REMOVE) {
        node.remove();
        return FilterResult.STOP;
    }
    return FilterResult.CONTINUE;
}

public static FilterResult filter(NodeFilter filter, Node root) {
    Node node = root;
    int depth = 0;

    while (node != null) {
        FilterResult result = traverseNode(filter, node, depth);
        if (result == FilterResult.STOP)
            return result;
        while (true) {
            node = node.nextSibling();
            if (node == null) break;
            result = traverseNode(filter, node, depth);
            if (result == FilterResult.STOP)
                return result;
        }
        if (depth == 0) {
            node = node.parentNode();
            depth--;
            if (node != null) {
                result = traverseNode(filter, node, depth, true);
                if (result == FilterResult.STOP)
                    return result;
            }
        }
    }
    return FilterResult.CONTINUE;
}