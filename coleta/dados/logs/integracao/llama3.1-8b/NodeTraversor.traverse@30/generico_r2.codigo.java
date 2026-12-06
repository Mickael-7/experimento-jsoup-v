public class NodeTraversor {

    // cursor state
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    private static Node getFirstChild(Node node) {
        return node.childNode(0);
    }

    private static boolean hasChildren(Node node) {
        return node.childNodeSize() > 0;
    }

    private static Node getNextSibling(Node node) {
        return node.nextSibling();
    }

    private static Node getParentNode(Node node) {
        return node.parentNode();
    }

    private static int getSiblingIndex(Node node) {
        return node.siblingIndex();
    }

    private static int getChildNodeSize(Node node) {
        return node.childNodeSize();
    }

    private static Node getChildNode(Node node, int index) {
        return node.childNode(index);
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
                Node parent = getParentNode(node);
                Node next = getNextSibling(node);
                int sibIndex = getSiblingIndex(node);

                visitor.head(node, depth);

                if (hasChildren(node)) {
                    node = getFirstChild(node);
                    depth++;
                    state = VisitHead;
                    continue;
                }

                if (parent != null && node == parent.childNode(sibIndex)) {
                    Node boundary = depth == 0 ? rootNext : next;
                    if (boundary == null) {
                        break;
                    } else {
                        node = boundary;
                    }
                }

                if (parent != null) {
                    node = parent;
                    depth--;
                    state = VisitTail;
                } else {
                    break;
                }
            }

            if (state == VisitTail) {
                Node next = getNextSibling(node);
                if (next == null) {
                    break;
                }
                node = next;
                state = VisitHead;
                continue;
            }

            visitor.tail(node, depth);

            Node next = getNextSibling(node);
            if (depth == 0) {
                if (next == null || next == rootNext) {
                    break;
                }
                node = next;
                state = VisitHead;
            } else if (next != null) {
                node = next;
                state = VisitHead;
            } else {
                node = getParentNode(node);
                depth--;
                state = VisitTail;
            }
        }
    }
}