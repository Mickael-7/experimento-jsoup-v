public static void traverse(NodeVisitor visitor, Node root) {
    Validate.notNull(visitor);
    Validate.notNull(root);
    traverseHelper(root, visitor, 0, VisitHead);
}

private static void traverseHelper(Node node, NodeVisitor visitor, int depth, byte state) {
    if (state == VisitHead) {
        visitor.head(node, depth);
        traverseAfterHead(node, visitor, depth, state);
    } else if (state == AfterHead) {
        traverseIntoChildren(node, visitor, depth);
    } else {
        visitor.tail(node, depth);
        traverseNextNode(node, visitor, depth);
    }
}

private static void traverseAfterHead(Node node, NodeVisitor visitor, int depth, byte state) {
    Node parent = node.parentNode();
    Node next = node.nextSibling();
    int sibIndex = parent != null ? node.siblingIndex() : 0;

    if (parent != null && node.parentNode() != parent) {
        Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
        Node boundary = depth == 0 ? root.nextSibling() : next;
        if (occupant != null && occupant != boundary) {
            node = occupant;
            state = AfterHead;
        } else if (depth == 0) {
            break;
        } else if (next != null && next.parentNode() == parent) {
            node = next;
        } else {
            node = parent;
            depth--;
            state = VisitTail;
        }
    } else {
        state = AfterHead;
    }
    traverseHelper(node, visitor, depth, state);
}

private static void traverseIntoChildren(Node node, NodeVisitor visitor, int depth) {
    if (node.childNodeSize() > 0) {
        node = node.childNode(0);
        depth++;
        traverseHelper(node, visitor, depth, VisitHead);
    }
}

private static void traverseNextNode(Node node, NodeVisitor visitor, int depth) {
    Node next = node.nextSibling();
    if (depth == 0) {
        if (next == null || next == root.nextSibling()) {
            break;
        }
        node = next;
    } else if (next != null) {
        node = next;
    } else {
        node = node.parentNode();
        depth--;
        traverseHelper(node, visitor, depth, VisitTail);
    }
    traverseHelper(node, visitor, depth, VisitHead);
}