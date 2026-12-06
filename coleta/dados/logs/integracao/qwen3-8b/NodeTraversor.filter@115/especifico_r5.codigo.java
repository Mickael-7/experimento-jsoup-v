package org.jsoup.select;

import org.jsoup.helper.Validate;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.NodeFilter.FilterResult;

public class NodeTraversor {
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    public static void traverse(NodeVisitor visitor, Node root) {
        Validate.notNull(visitor);
        Validate.notNull(root);
        Node node = root;
        final Node rootNext = root.nextSibling();
        int depth = 0;
        byte state = VisitHead;

        while (true) {
            visitHead(node, depth, visitor, rootNext, state, root, node, rootNext, depth);
            if (state == AfterHead && node.childNodeSize() > 0) {
                node = node.childNode(0);
                depth++;
                state = VisitHead;
                continue;
            }
            visitTail(node, depth, visitor);
            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == rootNext) break;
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

    private static void visitHead(Node node, int depth, NodeVisitor visitor, Node rootNext, byte state, Node root, Node current, Node rootNextCopy, int depthCopy) {
        Node parent = node.parentNode();
        Node next = node.nextSibling();
        int sibIndex = parent != null ? node.siblingIndex() : 0;

        visitor.head(node, depth);

        if (parent != null && node.parentNode() != parent) {
            Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
            Node boundary = depth == 0 ? rootNext : next;
            if (occupant != null && occupant != boundary) {
                node = occupant;
                state = AfterHead;
            } else if (depth == 0) {
                state = VisitTail;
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
    }

    private static void visitTail(Node node, int depth, NodeVisitor visitor) {
        visitor.tail(node, depth);
    }

    public static void traverse(NodeVisitor visitor, Elements elements) {
        Validate.notNull(visitor);
        Validate.notNull(elements);
        for (Element el : elements)
            traverse(visitor, el);
    }

    public static FilterResult filter(NodeFilter filter, Node root) {
        Node node = root;
        int depth = 0;

        while (node != null) {
            FilterResult result = filter.head(node, depth);
            if (result == FilterResult.STOP)
                return result;
            descendIntoChild(filter, node, depth, result);
            if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
                node = node.childNode(0);
                ++depth;
                continue;
            }
            traverseSiblings(filter, node, depth, result);
            if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                result = filter.tail(node, depth);
                if (result == FilterResult.STOP)
                    return result;
            }
            if (node == root)
                return result;
            Node prev = node;
            node = node.nextSibling();
            if (result == FilterResult.REMOVE)
                prev.remove();
        }
        return FilterResult.CONTINUE;
    }

    private static void descendIntoChild(NodeFilter filter, Node node, int depth, FilterResult result) {
        if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
            node = node.childNode(0);
            ++depth;
        }
    }

    private static void traverseSiblings(NodeFilter filter, Node node, int depth, FilterResult result) {
        while (true) {
            assert node != null; // depth > 0, so has parent
            if (!(node.nextSibling() == null && depth > 0)) break;
            if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                FilterResult tailResult = filter.tail(node, depth);
                if (tailResult == FilterResult.STOP)
                    return;
            }
            Node prev = node;
            node = node.parentNode();
            depth--;
            if (result == FilterResult.REMOVE)
                prev.remove();
            result = FilterResult.CONTINUE;
        }
    }

    public static void filter(NodeFilter filter, Elements elements) {
        Validate.notNull(filter);
        Validate.notNull(elements);
        for (Element el : elements)
            if (filter(filter, el) == FilterResult.STOP)
                break;
    }
}