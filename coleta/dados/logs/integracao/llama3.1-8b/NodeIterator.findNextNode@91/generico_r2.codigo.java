private @Nullable T findNextNode() {
    return findNextNodeInternal(current);
}

private @Nullable T findNextNodeInternal(Node node) {
    if (node == null) return null;

    if (node.hasChildNodes()) {
        return findNextNodeFromFirstChild(node);
    } else if (node == root) {
        return null; // complete when all children of root are fully visited
    } else if (node.nextSibling() != null) {
        return findNextNodeFromSibling(node);
    } else {
        return findNextNodeFromParent(node);
    }
}

private @Nullable T findNextNodeFromFirstChild(Node node) {
    Node child = node.childNode(0);
    while (child != null) {
        if (type.isInstance(child)) {
            return type.cast(child);
        }
        child = child.nextSibling();
    }
    return findNextNodeFromParent(node);
}

private @Nullable T findNextNodeFromSibling(Node node) {
    Node sibling = node.nextSibling();
    while (sibling != null) {
        if (type.isInstance(sibling)) {
            return type.cast(sibling);
        }
        sibling = sibling.nextSibling();
    }
    return findNextNodeFromParent(node);
}

private @Nullable T findNextNodeFromParent(Node node) {
    Node parent = node.parent();
    while (parent != null) {
        if (type.isInstance(parent)) {
            return type.cast(parent);
        }
        parent = parent.parent();
    }
    return null;
}