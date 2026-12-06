public static void traverse(NodeVisitor visitor, Node root) {
    Validate.notNull(visitor);
    Validate.notNull(root);
    Node node = root;
    final Node rootNext = root.nextSibling(); // don't traverse siblings beyond the original root
    int depth = 0;
    byte state = VisitHead;

    while (true) {
        if (state == VisitHead) {
            visitHead(visitor, node, depth, rootNext);
            state = stateAfterHead(node, rootNext, depth);
        } else if (state == AfterHead) {
            visitAfterHead(node, depth, rootNext);
            state = stateAfterAfterHead(node, depth, rootNext);
        } else {
            visitTail(node, depth);
            state = stateAfterTail(node, depth, rootNext);
        }
    }
}

private static void visitHead(NodeVisitor visitor, Node node, int depth, Node rootNext) {
    Node parent = node.parentNode();
    Node next = node.nextSibling();
    int sibIndex = parent != null ? node.siblingIndex() : 0;

    visitor.head(node, depth);

    if (parent != null && node.parentNode() != parent) { // removed / replaced / moved
        Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
        Node boundary = depth == 0 ? rootNext : next;   // don't advance beyond this node when resuming
        if (occupant != null && occupant != boundary) {
            node = occupant;
            state = AfterHead;                          // continue from that slot without re-heading it
        } else if (depth == 0) {                        // root detached or replaced
            return;
        } else if (next != null && next.parentNode() == parent) {
            node = next;                                // old slot is empty or shifted to the original next, visit
        } else {                                        // removed last child; tail the parent next
            node = parent;
            depth--;
            state = VisitTail;
        }
    } else {
        state = AfterHead;
    }
}

private static byte stateAfterHead(Node node, Node rootNext, int depth) {
    return node.childNodeSize() > 0 ? VisitHead : VisitTail;
}

private static void visitAfterHead(Node node, int depth, Node rootNext) {
    if (node.childNodeSize() > 0) { // descend into current children
        node = node.childNode(0);
        depth++;
    }
}

private static byte stateAfterAfterHead(Node node, int depth, Node rootNext) {
    return depth == 0 ? VisitHead : VisitTail;
}

private static void visitTail(Node node, int depth) {
    Node next = node.nextSibling();
    if (depth == 0) {
        if (next == null || next == rootSibling(node)) return; // done with the original root range
        node = next;
    } else if (next != null) { // traverse siblings
        node = next;
    } else {                // no siblings left, ascend
        node = node.parentNode();
        depth--;
    }
}

private static byte stateAfterTail(Node node, int depth, Node rootNext) {
    return depth == 0 ? VisitHead : VisitTail;
}

private static Node rootSibling(Node node) {
    return node.parentNode().childNode(0);
}

private static class VisitHeadState {
    boolean descendIntoChildren;
}

private static class VisitAfterHeadState {
    boolean descendIntoChildren;
}

private static class VisitTailState {
    boolean descendIntoSiblings;
}