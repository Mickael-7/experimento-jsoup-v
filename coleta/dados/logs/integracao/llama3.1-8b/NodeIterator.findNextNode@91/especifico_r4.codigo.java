private @Nullable T findNextNode() {
    return findNextNodeHelper(current, root);
}

private @Nullable T findNextNodeHelper(Node node, Node root) {
    Node nextNode = getNextNode(node, root);
    while (nextNode != null && !type.isInstance(nextNode)) {
        nextNode = getNextNode(nextNode, root);
    }
    return type.isInstance(nextNode) ? type.cast(nextNode) : null;
}

private Node getNextNode(Node node, Node root) {
    if (node.childNodeSize() > 0) {
        return node.childNode(0);
    } else if (root.equals(node)) {
        return null;
    } else if (node.nextSibling() != null) {
        return node.nextSibling();
    } else {
        Node parentNode = node.parent();
        if (parentNode == null || root.equals(parentNode)) {
            return null;
        }
        if (parentNode.nextSibling() != null) {
            return parentNode.nextSibling();
        }
        return getNextNode(parentNode, root);
    }
}