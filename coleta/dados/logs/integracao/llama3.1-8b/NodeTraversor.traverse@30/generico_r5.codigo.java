/**
 * A depth-first node traversor. Use to walk through all nodes under and including the specified root node, in document order.
 * The {@link NodeVisitor#head(Node, int)} and {@link NodeVisitor#tail(Node, int)} methods will be called for each node.
 */
public class NodeTraversor {

    // cursor state
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    /**
     * Run a depth-first traverse of the root and all of its descendants.
     * @param visitor Node visitor.
     * @param root the initial node point to traverse.
     * @see NodeVisitor#traverse(Node root)
     */
    public static void traverse(NodeVisitor visitor, Node root) {
        Validate.notNull(visitor);
        Validate.notNull(root);
        Node node = root;
        final Node rootNext = root.nextSibling(); // don't traverse siblings beyond the original root
        int depth = 0;
        byte state = VisitHead;

        while (true) {
            if (state == VisitHead) {
                node = visitHeadNode(visitor, node, depth, rootNext);
            } else if (state == AfterHead) {
                node = visitAfterHeadNode(node, depth);
            } else if (state == VisitTail) {
                node = visitTailNode(visitor, node, depth);
            }
        }
    }

    private static Node visitHeadNode(NodeVisitor visitor, Node node, int depth, Node rootNext) {
        visitor.head(node, depth);

        if (node.parentNode() != node) {
            Node occupant = node.siblingIndex() < node.parentNode().childNodeSize() ? node.parentNode().childNode(node.siblingIndex()) : null;
            if (occupant != null && occupant != rootNext) {
                node = occupant;
                state = AfterHead; // continue from that slot without re-heading it
            } else if (depth == 0) {
                break;
            } else if (node.nextSibling() != null && node.nextSibling().parentNode() == node.parentNode()) {
                node = node.nextSibling(); // old slot is empty or shifted to the original next, visit
            } else {
                node = node.parentNode();
                depth--;
                state = VisitTail;
            }
        } else {
            state = AfterHead;
        }

        return node;
    }

    private static Node visitAfterHeadNode(Node node, int depth) {
        if (node.childNodeSize() > 0) {
            node = node.childNode(0);
            depth++;
            state = VisitHead;
        }

        return node;
    }

    private static Node visitTailNode(NodeVisitor visitor, Node node, int depth) {
        visitor.tail(node, depth);

        Node next = node.nextSibling();
        if (depth == 0) {
            if (next == null || next == rootNext) break; // done with the original root range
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

        return node;
    }
}