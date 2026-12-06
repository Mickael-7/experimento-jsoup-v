private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (hasChildren(node)) {
            node = getChildNode(node); // descend children
        } else if (isRoot(node)) {
            node = null; // complete when all children of root are fully visited
        } else if (hasNextSibling(node)) {
            node = getNextSibling(node); // in a descendant with no more children; traverse
        } else {
            while (true) {
                node = getParent(node); // pop out of descendants
                if (node == null || isRoot(node)) {
                    return null; // got back to root; complete
                }
                if (hasNextSibling(node)) {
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

private boolean isRoot(Node node) {
    return root.equals(node);
}

private boolean hasChildren(Node node) {
    return node.childNodeSize() > 0;
}

private Node getChildNode(Node node) {
    return node.childNode(0);
}

private boolean hasNextSibling(Node node) {
    return node.nextSibling() != null;
}

private Node getNextSibling(Node node) {
    return node.nextSibling();
}

private Node getParent(Node node) {
    return node.parent();
}