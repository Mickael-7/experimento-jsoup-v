public class NodeTraversor {

    // ...

    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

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
        byte state = VisitHead;

        while (true) {
            if (state == VisitHead) {
                FilterResult result = headTraversal(filter, node, depth);
                if (result == FilterResult.STOP)
                    return result;
                state = AfterHead;
                continue;
            }

            if (state == AfterHead && node.childNodeSize() > 0) {
                node = node.childNode(0);
                depth++;
                state = VisitHead;
                continue;
            }

            FilterResult result = tailTraversal(filter, node, depth);
            if (result == FilterResult.STOP)
                return result;

            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == root.nextSibling()) break;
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

    private FilterResult headTraversal(NodeFilter filter, Node node, int depth) {
        FilterResult result = filter.head(node, depth);
        if (result == FilterResult.STOP)
            return result;

        if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
            node = node.childNode(0);
            depth++;
            return FilterResult.CONTINUE;
        }

        return FilterResult.CONTINUE;
    }

    private FilterResult tailTraversal(NodeFilter filter, Node node, int depth) {
        FilterResult result = filter.tail(node, depth);
        if (result == FilterResult.STOP)
            return result;

        if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
            result = filter.tail(node, depth);
            if (result == FilterResult.STOP)
                return result;
        }

        Node prev = node;
        node = node.parentNode();
        depth--;

        if (result == FilterResult.REMOVE)
            prev.remove();

        result = FilterResult.CONTINUE;

        return result;
    }
}