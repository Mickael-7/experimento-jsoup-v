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
            if (state == VisitHead) {
                // snapshot the current cursor position so we can recover if head() structurally changes it:
                Node parent   = node.parentNode();
                Node next     = node.nextSibling();
                int  sibIndex = parent != null ? node.siblingIndex() : 0;

                visitor.head(node, depth);

                // any structural changes?
                if (parent != null && node.parentNode() != parent) { // removed / replaced / moved
                    Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
                    // ^^ the node now at this node's former position
                    Node boundary = depth == 0 ? rootNext : next;   // don't advance beyond this node when resuming
                    if (occupant != null && occupant != boundary) {
                        node = occupant;
                        state = AfterHead;                          // continue from that slot without re-heading it
                    } else if (depth == 0) {                        // root detached or replaced
                        break;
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
                continue;                                           // next loop handles the updated node/state
            }

            if (state == AfterHead && node.childNodeSize() > 0) { // descend into current children
                node = node.childNode(0);
                depth++;
                state = VisitHead;
                continue;
            }

            visitor.tail(node, depth);

            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == rootNext) break; // done with the original root range
                node = next;
                state = VisitHead;
            } else if (next != null) { // traverse siblings
                node = next;
                state = VisitHead;
            } else {                // no siblings left, ascend
                node = node.parentNode();
                depth--;
                state = VisitTail;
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
        if (shouldStopNode(filter, node, depth)) {
            return FilterResult.STOP;
        }

        if (shouldContinueChildren(filter, node, depth)) {
            node = node.childNode(0);
            depth++;
            continue;
        }

        if (shouldStopAfterChildren(filter, node, depth)) {
            return FilterResult.STOP;
        }

        Node prev = node;
        node = node.parentNode();
        depth--;

        if (shouldRemoveNode(filter, node, depth)) {
            prev.remove();
        }

        if (node == null || (node.nextSibling() == null && depth > 0)) {
            break;
        }
    }

    return FilterResult.CONTINUE;
}

    /**
 * Verifica se o nó atual deve ser removido.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser removido, false caso contrário.
 */
private static boolean shouldRemoveNode(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.REMOVE;
}

    /**
 * Verifica se o nó atual deve ser continuado.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser continuado, false caso contrário.
 */
private static boolean shouldContinueNode(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.CONTINUE;
}

    /**
 * Verifica se os filhos do nó atual devem ser continuados.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se os filhos devem ser continuados, false caso contrário.
 */
private static boolean shouldContinueChildren(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN;
}

    /**
 * Verifica se o nó atual deve ser parado.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser parado, false caso contrário.
 */
private static boolean shouldStopNode(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.head(node, depth);
    return result == FilterResult.STOP;
}

    /**
 * Verifica se o nó atual deve ser continuado após a visita de seus filhos.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser continuado, false caso contrário.
 */
private static boolean shouldContinueAfterChildren(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.tail(node, depth);
    return result == FilterResult.CONTINUE;
}

    /**
 * Verifica se o nó atual deve ser parado após a visita de seus filhos.
 * 
 * @param filter O filtro de nós.
 * @param node O nó atual.
 * @param depth A profundidade atual do nó.
 * @return True se o nó deve ser parado, false caso contrário.
 */
private static boolean shouldStopAfterChildren(NodeFilter filter, Node node, int depth) {
    FilterResult result = filter.tail(node, depth);
    return result == FilterResult.STOP;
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
