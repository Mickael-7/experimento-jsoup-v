private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (hasChildren(node)) {
            node = getNodeFirstChild(node); // descend children
        } else if (node == root) {
            node = null; // complete when all children of root are fully visited
        } else if (nodeHasNextSibling(node)) {
            node = getNextSibling(node); // in a descendant with no more children; traverse
        } else {
            while (true) {
                node = node.getParent(); // pop out of descendants
                if (node == null || node == root) {
                    return null; // got back to root; complete
                }
                if (nodeHasNextSibling(node)) {
                    node = getNextSibling(node); // traverse
                    break;
                }
            }
        }
        if (node == null) {
            return null; // reached the end
        }
        if (type.isInstance(node)) {
            return type.cast(node);
        }
    }
}

private boolean hasChildren(Node node) {
    return node.childNodeSize() > 0;
}

private Node getNodeFirstChild(Node node) {
    return node.childNode(0);
}

private boolean nodeHasNextSibling(Node node) {
    return node.nextSibling() != null;
}

private Node getNextSibling(Node node) {
    return node.nextSibling();
}