private @Nullable T findNextNode() {
    T result = findNextNodeChild();
    if (result != null) return result;
    
    result = findNextNodeSibling();
    if (result != null) return result;

    return findNextNodeParent();
}

private @Nullable T findNextNodeChild() {
    Node node = current;
    while (true) {
        if (node.childNodeSize() > 0)
            return type.cast(node.childNode(0));
        else if (root.equals(node))
            return null;
        else if (node.nextSibling() != null)
            node = node.nextSibling();
        else {
            while (true) {
                node = node.parent();
                if (node == null || root.equals(node))
                    return null;
                if (node.nextSibling() != null) {
                    node = node.nextSibling();
                    break;
                }
            }
        }
        if (node == null)
            return null;
    }
}

private @Nullable T findNextNodeSibling() {
    Node node = current;
    while (true) {
        if (node.nextSibling() != null)
            return type.cast(node.nextSibling());
        else if (node.parent() == null || root.equals(node.parent()))
            return null;
        else
            node = node.parent();
    }
}

private @Nullable T findNextNodeParent() {
    Node node = current.parent();
    while (true) {
        if (node == null || root.equals(node))
            return null;
        if (type.isInstance(node))
            return type.cast(node);
        else
            node = node.parent();
    }
}