private static Node visitHead(NodeVisitor visitor, Node node, int depth) {
    Validate.notNull(visitor);
    Validate.notNull(node);
    visitor.head(node, depth);

    Node parent = node.parentNode();
    Node next = node.nextSibling();
    int sibIndex = parent != null ? node.siblingIndex() : 0;
    Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;

    if (parent != null && node.parentNode() != parent) {
        Node boundary = depth == 0 ? node.nextSibling() : next;
        if (occupant != null && occupant != boundary) {
            return occupant;
        } else if (depth == 0) {
            return null;
        } else if (next != null && next.parentNode() == parent) {
            return next;
        } else {
            return parent;
        }
    } else {
        return node;
    }
}

private static Node visitTail(NodeVisitor visitor, Node node, int depth) {
    Validate.notNull(visitor);
    Validate.notNull(node);
    visitor.tail(node, depth);
    return node;
}

public static void traverse(NodeVisitor visitor, Node root) {
    Validate.notNull(visitor);
    Validate.notNull(root);
    Node node = root;
    final Node rootNext = root.nextSibling(); // don't traverse siblings beyond the original root
    int depth = 0;
    byte state = VisitHead;

    while (true) {
        if (state == VisitHead) {
            node = visitHead(visitor, node, depth);
            if (node == null) break;
            state = AfterHead;
            continue;
        }

        if (state == AfterHead && node.childNodeSize() > 0) { // descend into current children
            node = node.childNode(0);
            depth++;
            state = VisitHead;
            continue;
        }

        node = visitTail(visitor, node, depth);

        Node next = node.nextSibling();
        if (depth == 0) {
            if (next == null || next == rootNext) break; // done with the original root range
            node = next;
            state = VisitHead;
        } else if (next != null) { // traverse siblings
            node = next;
            state = VisitHead;
        } else {                // no siblings left, ascend
            node = node.parentNode();
            depth--;
            state = VisitTail;
        }
    }
}