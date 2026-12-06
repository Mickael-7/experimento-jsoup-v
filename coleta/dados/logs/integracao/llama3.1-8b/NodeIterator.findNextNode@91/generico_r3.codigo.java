/**
 * Find the next node that matches the type.
 *
 * This method iterates over the tree, starting from the current node, and returns the next node that matches the type.
 * If no more nodes are found, it returns null.
 *
 * @return the next node that matches the type, or null if no more nodes are found
 */
private @Nullable T findNextNode() {
    Node node = findNextNodeFromCurrent();
    while (node != null) {
        if (type.isInstance(node)) {
            return type.cast(node);
        }
        node = findNextNodeFromChild(node);
    }
    return null;
}

/**
 * Find the next node that matches the type, starting from the current node.
 *
 * This method iterates over the tree, starting from the current node, and returns the next node that matches the type.
 * If no more nodes are found, it returns null.
 *
 * @return the next node that matches the type, or null if no more nodes are found
 */
private @Nullable Node findNextNodeFromCurrent() {
    if (current.hasChildNodes()) {
        return current.childNode(0);
    } else if (current.nextSibling() != null) {
        return current.nextSibling();
    } else {
        return findNextNodeFromParent(current);
    }
}

/**
 * Find the next node that matches the type, starting from a given node.
 *
 * This method iterates over the tree, starting from the given node, and returns the next node that matches the type.
 * If no more nodes are found, it returns null.
 *
 * @param node the node to start from
 * @return the next node that matches the type, or null if no more nodes are found
 */
private @Nullable Node findNextNodeFromChild(Node node) {
    if (node.hasChildNodes()) {
        return node.childNode(0);
    } else if (node.nextSibling() != null) {
        return node.nextSibling();
    } else {
        return findNextNodeFromParent(node);
    }
}

/**
 * Find the next node that matches the type, starting from a given parent node.
 *
 * This method iterates over the tree, starting from the given parent node, and returns the next node that matches the type.
 * If no more nodes are found, it returns null.
 *
 * @param node the parent node to start from
 * @return the next node that matches the type, or null if no more nodes are found
 */
private @Nullable Node findNextNodeFromParent(Node node) {
    Node parent = node.parent();
    if (parent == null || parent == root) {
        return null;
    }
    return parent.nextSibling();
}