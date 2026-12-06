package org.jsoup.select;

import org.jsoup.helper.Validate;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.NodeFilter.FilterResult;

/**
 A depth-first node traversor. Use to walk through all nodes under and including the specified root node, in document
 order. The {@link NodeVisitor#head(Node, int)} and {@link NodeVisitor#tail(Node, int)} methods will be called for
 each node.
 <p>During the <code>head()</code> visit, DOM structural changes around the node currently being visited are
 supported, including {@link Node#replaceWith(Node)} and {@link Node#remove()}. See
 {@link NodeVisitor#head(Node, int) head()} for the traversal contract after mutation. Other non-structural node
 changes are also supported.</p>
 <p>DOM structural changes to the current node are not supported during the <code>tail()</code> visit.</p>
 */
public class NodeTraversor {
    // cursor state
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    /**
     Run a depth-first traverse of the root and all of its descendants.
     @param visitor Node visitor.
     @param root the initial node point to traverse.
     @see NodeVisitor#traverse(Node root)
     */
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

    /**
     Run a depth-first traversal of each Element.
     @param visitor Node visitor.
     @param elements Elements to traverse.
     */
    public static void traverse(NodeVisitor visitor, Elements elements) {
        Validate.notNull(visitor);
        Validate.notNull(elements);
        for (Element el : elements)
            traverse(visitor, el);
    }

    /**
     Run a depth-first controllable traversal of the root and all of its descendants.
     @param filter NodeFilter visitor.
     @param root the root node point to traverse.
     @return The filter result of the root node, or {@link FilterResult#STOP}.

     @see NodeFilter
     */
    public static FilterResult filter(NodeFilter filter, Node root) {
        Node node = root;
        int depth = 0;

        while (node != null) {
            FilterResult result = filter.head(node, depth);
            if (result == FilterResult.STOP)
                return result;
            // Descend into child nodes:
            if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
                node = node.childNode(0);
                ++depth;
                continue;
            }
            // No siblings, move upwards:
            while (true) {
                assert node != null; // depth > 0, so has parent
                if (!(node.nextSibling() == null && depth > 0)) break;
                // 'tail' current node:
                if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                    result = filter.tail(node, depth);
                    if (result == FilterResult.STOP)
                        return result;
                }
                Node prev = node; // In case we need to remove it below.
                node = node.parentNode();
                depth--;
                if (result == FilterResult.REMOVE)
                    prev.remove(); // Remove AFTER finding parent.
                result = FilterResult.CONTINUE; // Parent was not pruned.
            }
            // 'tail' current node, then proceed with siblings:
            if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                result = filter.tail(node, depth);
                if (result == FilterResult.STOP)
                    return result;
            }
            if (node == root)
                return result;
            Node prev = node; // In case we need to remove it below.
            node = node.nextSibling();
            if (result == FilterResult.REMOVE)
                prev.remove(); // Remove AFTER finding sibling.
        }
        // root == null?
        return FilterResult.CONTINUE;
    }

    /**
     Run a depth-first controllable traversal of each Element.
     @param filter NodeFilter visitor.
     @see NodeFilter
     */
    public static void filter(NodeFilter filter, Elements elements) {
        Validate.notNull(filter);
        Validate.notNull(elements);
        for (Element el : elements)
            if (filter(filter, el) == FilterResult.STOP)
                break;
    }
}
