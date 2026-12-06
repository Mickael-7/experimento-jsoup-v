private boolean isNextSibling(Node node) {
    return node != null && node.parent().equals(current) && node.nextSibling() != null;
}

private boolean isCurrentNode(Node node) {
    return node != null && node.equals(current);
}

private boolean isRootNode(Node node) {
    return node != null && root.equals(node);
}

private boolean hasChildNodes(Node node) {
    return node != null && node.childNodeSize() > 0;
}

private boolean isParentless(Node node) {
    return node != null && !node.hasParent();
}

private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (hasChildNodes(node)) {
            node = node.childNode(0); // descend children
        } else if (isRootNode(node)) {
            node = null; // complete when all children of root are fully visited
        } else if (isNextSibling(node)) {
            node = node.nextSibling(); // in a descendant with no more children; traverse
        } else if (isParentless(node)) {
            node = node.parent(); // pop out of descendants
            if (node == null || isRootNode(node)) {
                return null; // got back to root; complete
            } else if (isNextSibling(node)) {
                node = node.nextSibling(); // traverse
                break;
            }
        } else {
            return null; // reached the end
        }
        if (node == null) {
            return null; // reached the end
        }

        if (type.isInstance(node)) {
            return type.cast(node);
        }
    }
}