public class NodeTraversor {
    // cursor state
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    private static Node visitHead(Node node, int depth, NodeVisitor visitor) {
        visitor.head(node, depth);
        Node parent = node.parentNode();
        Node next = node.nextSibling();
        int sibIndex = parent != null ? node.siblingIndex() : 0;
        Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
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
    }

    private static void visitAfterHead(Node node, NodeVisitor visitor) {
        visitor.tail(node, 0);
    }

    private static void visitChild(Node node, NodeVisitor visitor) {
        visitor.head(node, 0);
    }

    private static void visitSibling(Node node, NodeVisitor visitor) {
        visitor.tail(node, 0);
    }

    private static void visitParent(Node node, NodeVisitor visitor) {
        visitor.tail(node, 0);
    }

    private static Node visitHead(Node node, int depth, NodeVisitor visitor, byte state) {
        if (state == VisitHead) {
            return visitHead(node, depth, visitor);
        } else if (state == AfterHead && node.childNodeSize() > 0) {
            return node.childNode(0);
        } else {
            return null;
        }
    }

    private static void visitAfterHead(Node node, NodeVisitor visitor, byte state) {
        if (state == AfterHead) {
            visitAfterHead(node, visitor);
        }
    }

    private static void visitChild(Node node, NodeVisitor visitor, byte state) {
        if (state == AfterHead && node.childNodeSize() > 0) {
            visitChild(node, visitor);
            return;
        }
    }

    private static void visitSibling(Node node, NodeVisitor visitor, byte state) {
        if (state == VisitHead && node.nextSibling() != null) {
            visitSibling(node.nextSibling(), visitor);
        } else if (state == VisitTail && node.parentNode() != null) {
            visitSibling(node.parentNode(), visitor);
        }
    }

    private static void visitParent(Node node, NodeVisitor visitor, byte state) {
        if (state == VisitTail && node.parentNode() != null) {
            visitParent(node.parentNode(), visitor);
        }
    }

    /**
     Run a depth-first traverse of the root and all of its descendants.
     @param visitor Node visitor.
     @param root the initial node point to traverse.
     @see NodeVisitor#traverse(Node root)
     */
    public static void traverse(NodeVisitor visitor, Node root) {
        Validate.notNull(visitor);
        Validate.notNull(root);
        Node node = root;
        final Node rootNext = root.nextSibling(); // don't traverse siblings beyond the original root
        int depth = 0;
        byte state = VisitHead;

        while (true) {
            node = visitHead(node, depth, visitor, state);
            if (node == null) break;

            switch (state) {
                case VisitHead:
                    visitAfterHead(node, visitor);
                    break;
                case AfterHead:
                    visitChild(node, visitor, state);
                    break;
                case VisitTail:
                    visitSibling(node, visitor, state);
                    break;
            }

            if (depth == 0) {
                break;
            } else if (node == rootNext) {
                break;
            } else {
                state = VisitTail;
                depth--;
            }
        }
    }

    // os outros métodos não precisam ser refatorados
}