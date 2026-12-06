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
        if (type.isInstance(start)) {
            next = type.cast(start);
        }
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
        return findNextNodeInternal(node);
    }

    private @Nullable T findNextNodeInternal(Node node) {
        if (node == null) {
            return null;
        }

        if (type.isInstance(node)) {
            return type.cast(node);
        }

        Node child = node.childNode(0);
        if (child != null) {
            return findNextNodeInternal(child);
        }

        Node nextSibling = node.nextSibling();
        if (nextSibling != null) {
            return findNextNodeInternal(nextSibling);
        }

        Node parent = node.parent();
        if (parent == null || root.equals(parent)) {
            return null;
        }

        return findNextNodeInternal(parent);
    }

    @Override
    public void remove() {
        current.remove();
    }
}