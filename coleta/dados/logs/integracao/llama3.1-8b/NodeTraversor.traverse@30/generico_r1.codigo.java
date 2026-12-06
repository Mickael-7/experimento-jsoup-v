private static void traverse(NodeVisitor visitor, Node root) {
    Validate.notNull(visitor);
    Validate.notNull(root);
    Node node = root;
    final Node rootNext = root.nextSibling();
    int depth = 0;
    byte state = VisitHead;

    while (true) {
        visitNode(visitor, node, depth, state);
        if (state == VisitHead) {
            advanceToNextNode(node, depth, rootNext);
        } else {
            advanceToNextSibling(node, depth);
        }
        if (node == root && node.nextSibling() == null) {
            break;
        }
    }
}

private static void visitNode(NodeVisitor visitor, Node node, int depth, byte state) {
    if (state == VisitHead) {
        visitor.head(node, depth);
        handleStructuralChanges(node, depth, visitor);
    } else {
        visitor.tail(node, depth);
    }
}

private static void handleStructuralChanges(Node node, int depth, NodeVisitor visitor) {
    Node parent = node.parentNode();
    if (parent != null && node.parentNode() != parent) {
        Node occupant = node.siblingIndex() < parent.childNodeSize() ? parent.childNode(node.siblingIndex()) : null;
        if (occupant != null && occupant != node.nextSibling()) {
            node = occupant;
        } else if (node.nextSibling() != null && node.nextSibling().parentNode() == parent) {
            node = node.nextSibling();
        } else {
            node = node.parentNode();
            depth--;
            if (node.nextSibling() == null) {
                visitor.tail(node, depth);
            }
        }
    }
}

private static void advanceToNextNode(Node node, int depth, Node rootNext) {
    Node next = node.nextSibling();
    if (depth == 0 && next == null || next == rootNext) {
        return;
    }
    node = next;
    if (depth > 0) {
        node = node.childNode(0);
        depth++;
    }
}

private static void advanceToNextSibling(Node node, int depth) {
    Node next = node.nextSibling();
    if (next != null) {
        node = next;
    } else {
        node = node.parentNode();
        depth--;
        if (depth > 0) {
            node = node.nextSibling();
        }
    }
}