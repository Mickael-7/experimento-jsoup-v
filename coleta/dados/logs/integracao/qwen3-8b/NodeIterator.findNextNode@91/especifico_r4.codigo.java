package org.jsoup.nodes;

import org.jsoup.helper.Validate;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class NodeIterator<T extends Node> implements Iterator<T> {
    private Node root;
    private @Nullable T next;
    private Node current;
    private Node previous;
    private @Nullable Node currentParent;
    private final Class<T> type;

    public NodeIterator(Node start, Class<T> type) {
        Validate.notNull(start);
        Validate.notNull(type);
        this.type = type;
        restart(start);
    }

    public static NodeIterator<Node> from(Node start) {
        return new NodeIterator<>(start, Node.class);
    }

    public void restart(Node start) {
        if (type.isInstance(start))
            next = type.cast(start);

        root = previous = current = start;
        currentParent = current.parent();
    }

    @Override
    public boolean hasNext() {
        maybeFindNext();
        return next != null;
    }

    @Override
    public T next() {
        maybeFindNext();
        if (next == null) throw new NoSuchElementException();

        T result = next;
        previous = current;
        current = next;
        currentParent = current.parent();
        next = null;
        return result;
    }

    private void maybeFindNext() {
        if (next != null) return;

        if (currentParent != null && !current.hasParent()) {
            current = previous;
        }

        next = findNextNode();
    }

    private @Nullable T findNextNode() {
        Node node = current;
        Node nextNode = findNextNodeInSubtree(node);
        if (nextNode != null) {
            return type.cast(nextNode);
        }

        return findNextNodeInParentChain(node);
    }

    private @Nullable Node findNextNodeInSubtree(Node node) {
        if (node.childNodeSize() > 0) {
            return node.childNode(0);
        }

        if (root.equals(node)) {
            return null;
        }

        if (node.nextSibling() != null) {
            return node.nextSibling();
        }

        return null;
    }

    private @Nullable Node findNextNodeInParentChain(Node node) {
        while (true) {
            node = node.parent();
            if (node == null || root.equals(node)) {
                return null;
            }

            if (node.nextSibling() != null) {
                return node.nextSibling();
            }
        }
    }

    @Override
    public void remove() {
        current.remove();
    }
}