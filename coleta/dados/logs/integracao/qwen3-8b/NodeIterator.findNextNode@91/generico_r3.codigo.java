private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node == null) {
            return null;
        }

        if (type.isInstance(node)) {
            return type.cast(node);
        }

        Node nextSibling = node.nextSibling();
        if (nextSibling != null) {
            node = nextSibling;
            continue;
        }

        Node firstChild = node.childNode(0);
        if (firstChild != null) {
            node = firstChild;
            continue;
        }

        while (true) {
            Node parent = node.parent();
            if (parent == null || root.equals(parent)) {
                return null;
            }

            node = parent.nextSibling();
            if (node != null) {
                break;
            }
        }
    }
}