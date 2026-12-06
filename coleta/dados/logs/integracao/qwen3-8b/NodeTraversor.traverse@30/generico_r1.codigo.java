public static void traverse(NodeVisitor visitor, Node root) {
    Validate.notNull(visitor);
    Validate.notNull(root);
    traverse(visitor, root, 0);
}

private static void traverse(NodeVisitor visitor, Node node, int depth) {
    Node parent = node.parentNode();
    Node next = node.nextSibling();
    int sibIndex = parent != null ? node.siblingIndex() : 0;

    visitor.head(node, depth);

    if (parent != null && node.parentNode() != parent) {
        Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
        Node boundary = depth == 0 ? node.nextSibling() : next;

        if (occupant != null && occupant != boundary) {
            traverse(visitor, occupant, depth);
        } else if (depth == 0) {
            return;
        } else if (next != null && next.parentNode() == parent) {
            traverse(visitor, next, depth);
        } else {
            traverse(visitor, parent, depth - 1);
        }
    } else {
        if (node.childNodeSize() > 0) {
            traverse(visitor, node.childNode(0), depth + 1);
        }
    }

    visitor.tail(node, depth);

    Node nextSibling = node.nextSibling();
    if (depth == 0) {
        if (nextSibling == null || nextSibling == node.nextSibling()) {
            return;
        }
        traverse(visitor, nextSibling, depth);
    } else if (nextSibling != null) {
        traverse(visitor, nextSibling, depth);
    } else {
        traverse(visitor, node.parentNode(), depth - 1);
    }
}