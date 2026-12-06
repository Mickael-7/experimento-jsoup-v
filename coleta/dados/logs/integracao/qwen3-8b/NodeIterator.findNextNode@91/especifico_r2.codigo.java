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
        if (node == null) return null;

        if (hasNextChild(node)) {
            node = node.childNode(0);
        } else if (isRoot(node)) {
            return null;
        } else if (hasNextSibling(node)) {
            node = node.nextSibling();
        } else {
            node = popOutOfDescendants();
        }

        if (node == null) return null;

        if (isTargetType(node)) {
            return type.cast(node);
        }

        return findNextNode();
    }

    private boolean hasNextChild(Node node) {
        return node.childNodeSize() > 0;
    }

    private boolean isRoot(Node node) {
        return root.equals(node);
    }

    private boolean hasNextSibling(Node node) {
        return node.nextSibling() != null;
    }

    private Node popOutOfDescendants() {
        Node parent = node.parent();
        if (parent == null || root.equals(parent)) {
            return null;
        }

        if (hasNextSibling(parent)) {
            return parent.nextSibling();
        }

        return popOutOfDescendants();
    }

    private boolean isTargetType(Node node) {
        return type.isInstance(node);
    }

    @Override
    public void remove() {
        current.remove();
    }
}