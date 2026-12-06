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

        Node nextNode = findNextNodeInTree(node);
        if (nextNode != null && type.isInstance(nextNode)) {
            return type.cast(nextNode);
        }

        return null;
    }

    private Node findNextNodeInTree(Node node) {
        Node child = findFirstChild(node);
        if (child != null) {
            return child;
        }

        if (node == root) {
            return null;
        }

        Node nextSibling = findNextSibling(node);
        if (nextSibling != null) {
            return nextSibling;
        }

        return findNextNodeInParent(node);
    }

    private Node findFirstChild(Node node) {
        if (node.childNodeSize() > 0) {
            return node.childNode(0);
        }
        return null;
    }

    private Node findNextSibling(Node node) {
        return node.nextSibling();
    }

    private Node findNextNodeInParent(Node node) {
        Node parent = node.parent();
        if (parent == null) {
            return null;
        }

        Node nextSibling = findNextSibling(node);
        if (nextSibling != null) {
            return nextSibling;
        }

        return findNextNodeInParent(parent);
    }
}