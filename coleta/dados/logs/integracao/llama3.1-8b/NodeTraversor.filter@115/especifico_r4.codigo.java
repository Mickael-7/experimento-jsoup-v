public static FilterResult filter(NodeFilter filter, Node root) {
    Node node = root;
    int depth = 0;

    while (node != null) {
        FilterResult result = doHead(node, depth);
        if (result == FilterResult.STOP) return result;

        if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
            node = childNode(node);
            ++depth;
            continue;
        }

        while (true) {
            assert node != null; // depth > 0, so has parent
            if (!(node.nextSibling() == null && depth > 0)) break;

            if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                result = doTail(node, depth);
                if (result == FilterResult.STOP) return result;
            }
            Node prev = node; // In case we need to remove it below.
            node = node.parentNode();
            depth--;
            if (result == FilterResult.REMOVE)
                prev.remove(); // Remove AFTER finding parent.
            result = FilterResult.CONTINUE; // Parent was not pruned.
        }

        if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
            result = doTail(node, depth);
            if (result == FilterResult.STOP) return result;
        }
        if (node == root) return result;

        Node prev = node; // In case we need to remove it below.
        node = node.nextSibling();
        if (result == FilterResult.REMOVE)
            prev.remove(); // Remove AFTER finding sibling.
    }
    return FilterResult.CONTINUE;
}

private static FilterResult doHead(Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    if (result == FilterResult.STOP) return result;

    if (result == FilterResult.CONTINUE) {
        if (node.childNodeSize() > 0) {
            return FilterResult.CONTINUE;
        } else {
            return FilterResult.CONTINUE;
        }
    }
    return result;
}

private static FilterResult doTail(Node node, int depth) {
    FilterResult result = filter.tail(node, depth);
    if (result == FilterResult.STOP) return result;

    if (result == FilterResult.CONTINUE) {
        if (node == root) {
            return FilterResult.CONTINUE;
        } else {
            return FilterResult.CONTINUE;
        }
    }
    return result;
}

private static Node childNode(Node node) {
    return node.childNode(0);
}