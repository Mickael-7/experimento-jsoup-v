public static FilterResult filter(NodeFilter filter, Node root) {
    Node node = root;
    int depth = 0;
    FilterResult result = filter.head(node, depth);
    if (result == FilterResult.STOP)
        return result;

    if (node.childNodeSize() > 0) {
        descendIntoChildren(filter, node, depth);
        if (result == FilterResult.STOP)
            return result;
    }

    while (node != null) {
        if (result == FilterResult.REMOVE) {
            Node prev = node;
            node = node.parentNode();
            depth--;
            prev.remove();
        } else {
            node = node.nextSibling();
        }
        if (node == null || node == root)
            break;

        result = filter.tail(node, depth);
        if (result == FilterResult.STOP)
            return result;
    }

    return FilterResult.CONTINUE;
}

private static void descendIntoChildren(NodeFilter filter, Node node, int depth) {
    Node child = node.childNode(0);
    depth++;
    while (child != null) {
        FilterResult result = filter.head(child, depth);
        if (result == FilterResult.STOP)
            return;
        if (result == FilterResult.CONTINUE) {
            child = child.childNode(0);
            depth++;
        } else {
            while (child != null) {
                filter.tail(child, depth);
                child = child.nextSibling();
                if (child == null)
                    break;
            }
            return;
        }
    }
}