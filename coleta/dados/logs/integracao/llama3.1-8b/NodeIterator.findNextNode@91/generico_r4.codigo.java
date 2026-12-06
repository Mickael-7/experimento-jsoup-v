private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node.childNodeSize() > 0) {
            node = node.childNode(0); // descend children
            if (type.isInstance(node)) {
                return type.cast(node);
            }
        } else if (root.equals(node)) {
            node = null; // complete when all children of root are fully visited
        } else if (node.nextSibling() != null) {
            node = node.nextSibling(); // in a descendant with no more children; traverse
            if (type.isInstance(node)) {
                return type.cast(node);
            }
        } else {
            while (true) {
                node = node.parent(); // pop out of descendants
                if (node == null || root.equals(node)) {
                    return null; // got back to root; complete
                }
                if (node.nextSibling() != null) {
                    node = node.nextSibling(); // traverse
                    break;
                }
            }
        }
        if (node == null) {
            return null; // reached the end
        }
    }
}

private boolean isInstance(Node node) {
    return type.isInstance(node);
}

private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node.childNodeSize() > 0) {
            node = node.childNode(0); // descend children
            if (isInstance(node)) {
                return type.cast(node);
            }
        } else if (root.equals(node)) {
            node = null; // complete when all children of root are fully visited
        } else if (node.nextSibling() != null) {
            node = node.nextSibling(); // in a descendant with no more children; traverse
            if (isInstance(node)) {
                return type.cast(node);
            }
        } else {
            while (true) {
                node = node.parent(); // pop out of descendants
                if (node == null || root.equals(node)) {
                    return null; // got back to root; complete
                }
                if (node.nextSibling() != null) {
                    node = node.nextSibling(); // traverse
                    break;
                }
            }
        }
        if (node == null) {
            return null; // reached the end
        }
    }
}