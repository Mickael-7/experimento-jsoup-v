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

        Node child = node.childNode(0);
        if (child != null) {
            node = child;
            continue;
        }

        Node parent = node.parent();
        if (parent == null || parent == root) {
            return null;
        }

        node = parent;
    }
}