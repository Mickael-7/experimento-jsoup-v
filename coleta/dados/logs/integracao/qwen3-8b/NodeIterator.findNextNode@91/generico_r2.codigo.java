private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node.childNodeSize() > 0) {
            node = node.childNode(0);
        } else if (root.equals(node)) {
            return null;
        } else if (node.nextSibling() != null) {
            node = node.nextSibling();
        } else {
            while (true) {
                node = node.parent();
                if (node == null || root.equals(node)) {
                    return null;
                }
                if (node.nextSibling() != null) {
                    node = node.nextSibling();
                    break;
                }
            }
        }
        if (type.isInstance(node)) {
            return type.cast(node);
        }
    }
}

private void maybeFindNext() {
    if (next != null) {
        return;
    }

    if (currentParent != null && !current.hasParent()) {
        current = previous;
    }

    next = findNextNode();
}