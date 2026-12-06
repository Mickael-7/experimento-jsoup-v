package org.jsoup.nodes;

import org.jsoup.helper.Validate;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 Iterate through a Node and its tree of descendants, in document order, and returns nodes of the specified type. This
 iterator supports structural changes to the tree during the traversal, such as {@link Node#remove()},
 {@link Node#replaceWith(Node)}, {@link Node#wrap(String)}, etc.
 <p>See also the {@link org.jsoup.select.NodeTraversor NodeTraversor} if {@code head} and {@code tail} callbacks are
 desired for each node.</p>
 @since 1.17.1
 */
public class NodeIterator<T extends Node> implements Iterator<T> {
    private Node root;                      // root / starting node
    private @Nullable T next;               // the next node to return
    private Node current;                   // the current (last emitted) node
    private Node previous;                  // the previously emitted node; used to recover from structural changes
    private @Nullable Node currentParent;   // the current node's parent; used to detect structural changes
    private final Class<T> type;            // the desired node class type

    /**
     Create a NoteIterator that will iterate the supplied node, and all of its descendants. The returned {@link #next}
     type will be filtered to the input type.
     * @param start initial node
     * @param type node type to filter for
     */
    public NodeIterator(Node start, Class<T> type) {
        Validate.notNull(start);
        Validate.notNull(type);
        this.type = type;

        restart(start);
    }

    /**
     Create a NoteIterator that will iterate the supplied node, and all of its descendants. All node types will be
     returned.
     * @param start initial node
     */
    public static NodeIterator<Node> from(Node start) {
        return new NodeIterator<>(start, Node.class);
    }

    /**
     Restart this Iterator from the specified start node. Will act as if it were newly constructed. Useful for e.g. to
     save some GC if the iterator is used in a tight loop.
     * @param start the new start node.
     */
    public void restart(Node start) {
        if (type.isInstance(start))
            next = type.cast(start); // first next() will be the start node

        root = previous = current = start;
        currentParent = current.parent();
    }

    @Override public boolean hasNext() {
        maybeFindNext();
        return next != null;
    }

    @Override public T next() {
        maybeFindNext();
        if (next == null) throw new NoSuchElementException();

        T result = next;
        previous = current;
        current = next;
        currentParent = current.parent();
        next = null;
        return result;
    }

    /**
     If next is not null, looks for and sets next. If next is null after this, we have reached the end.
     */
    private void maybeFindNext() {
        if (next != null) return;

        //  change detected (removed or replaced), redo from previous
        if (currentParent != null && !current.hasParent())
            current = previous;

        next = findNextNode();
    }

    private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node.childNodeSize() > 0) {
            // Descendo os filhos do nó atual
            Node child = node.childNode(0);
            // Verificando se o filho é da classe desejada
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            // Caso contrário, prosseguindo com o filho
            node = child;
        } else if (root.equals(node)) {
            // Chegou ao nó raiz, não há mais filhos a visitar
            return null;
        } else if (node.nextSibling() != null) {
            // Pula para o próximo irmão do nó atual
            node = node.nextSibling();
        } else {
            // Pula para o pai do nó atual
            node = node.parent();
            // Se o pai é nulo ou é o nó raiz, significa que não há mais nós a visitar
            if (node == null || root.equals(node)) {
                return null;
            }
            // Verificando se o pai tem próximo irmão
            if (node.nextSibling() != null) {
                // Pula para o próximo irmão do pai
                node = node.nextSibling();
                break;
            }
        }
    }
}

    private @Nullable T findNextNodeInCurrentSibling() {
    // Verificando se o nó atual tem próximo irmão
    if (node.nextSibling() != null) {
        // Pula para o próximo irmão do nó atual
        Node sibling = node.nextSibling();
        // Verificando se o próximo irmão é da classe desejada
        if (type.isInstance(sibling)) {
            return type.cast(sibling);
        }
    }
    return null;
}

    private @Nullable T findNextNodeInParent() {
    // Pula para o pai do nó atual
    Node parent = node.parent();
    // Se o pai é nulo ou é o nó raiz, significa que não há mais nós a visitar
    if (parent == null || root.equals(parent)) {
        return null;
    }
    // Verificando se o pai tem próximo irmão
    if (parent.nextSibling() != null) {
        // Pula para o próximo irmão do pai
        Node sibling = parent.nextSibling();
        // Verificando se o próximo irmão é da classe desejada
        if (type.isInstance(sibling)) {
            return type.cast(sibling);
        }
    }
    return null;
}

    private @Nullable T findNextNodeInCurrentChild() {
    // Verificando se o nó atual tem filhos
    if (node.childNodeSize() > 0) {
        // Descendo os filhos do nó atual
        Node child = node.childNode(0);
        // Verificando se o filho é da classe desejada
        if (type.isInstance(child)) {
            return type.cast(child);
        }
    }
    return null;
}

    @Override public void remove() {
        current.remove();
    }
}
