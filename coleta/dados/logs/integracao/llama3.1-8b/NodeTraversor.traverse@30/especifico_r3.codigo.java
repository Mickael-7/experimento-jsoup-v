public class NodeTraversor {
    // cursor state
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    private NodeTraversor() {
        // Não é permitido criar instâncias da classe.
    }

    private static void traverseChildren(NodeVisitor visitor, Node node, int depth) {
        if (node.childNodeSize() > 0) {
            node = node.childNode(0);
            depth++;
            traverse(visitor, node, depth);
        }
    }

    private static void visitHead(NodeVisitor visitor, Node node, int depth) {
        visitor.head(node, depth);
        traverseChildren(visitor, node, depth);
    }

    private static void visitTail(NodeVisitor visitor, Node node, int depth) {
        Node next = node.nextSibling();
        if (depth == 0) {
            if (next == null || next == node.parentNode().nextSibling()) {
                return;
            }
            node = next;
        } else if (next != null) {
            node = next;
        } else {
            node = node.parentNode();
            depth--;
        }
        visitor.tail(node, depth);
        traverseChildren(visitor, node, depth);
    }

    private static void doVisit(NodeVisitor visitor, Node node, int depth, byte state) {
        if (state == VisitHead) {
            visitHead(visitor, node, depth);
        } else if (state == AfterHead && depth > 0) {
            visitTail(visitor, node, depth);
        } else if (state == VisitTail) {
            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == node.parentNode().nextSibling()) {
                    return;
                }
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
            doVisit(visitor, node, depth, state);
        }
    }

    public static void traverse(NodeVisitor visitor, Node root) {
        Validate.notNull(visitor);
        Validate.notNull(root);
        Node node = root;
        final Node rootNext = root.nextSibling();
        int depth = 0;
        byte state = VisitHead;

        while (true) {
            if (node.parentNode() != null && node.parentNode().childNode(node.siblingIndex()) != node) {
                Node occupant = node.siblingIndex() < node.parentNode().childNodeSize() ? node.parentNode().childNode(node.siblingIndex()) : null;
                Node boundary = depth == 0 ? rootNext : node.nextSibling();
                if (occupant != null && occupant != boundary) {
                    node = occupant;
                    state = AfterHead;
                } else if (depth == 0) {
                    break;
                } else if (node.nextSibling() != null && node.nextSibling().parentNode() == node.parentNode()) {
                    node = node.nextSibling();
                } else {
                    node = node.parentNode();
                    depth--;
                    state = VisitTail;
                }
            } else {
                state = AfterHead;
            }
            doVisit(visitor, node, depth, state);
        }
    }
}