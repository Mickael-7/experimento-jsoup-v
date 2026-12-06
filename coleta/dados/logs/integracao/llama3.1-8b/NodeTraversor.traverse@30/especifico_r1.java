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
