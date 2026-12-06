public static void traverse(NodeVisitor visitor, Node root) {
    Validate.notNull(visitor);
    Validate.notNull(root);
    traverseInternal(visitor, root, 0, VisitHead);
}

private static void traverseInternal(NodeVisitor visitor, Node node, int depth, byte state) {
    while (true) {
        if (state == VisitHead) {
            Node parent = node.parentNode();
            Node next = node.nextSibling();
            int sibIndex = parent != null ? node.siblingIndex() : 0;

            visitor.head(node, depth);

            if (parent != null && node.parentNode() != parent) {
                Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
                Node boundary = depth == 0 ? node.nextSibling() : next;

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
            continue;
        }

        if (state == AfterHead && node.childNodeSize() > 0) {
            node = node.childNode(0);
            depth++;
            state = VisitHead;
            continue;
        }

        visitor.tail(node, depth);

        Node next = node.nextSibling();
        if (depth == 0) {
            if (next == null || next == node.nextSibling()) break;
            node = next;
            state = VisitHead;
        } else if (next != null) {
            node = next;
            state = VisitHead;
        } else {
            node = node.parentNode();
            depth--;
            state = VisitTail;
        }
    }
}