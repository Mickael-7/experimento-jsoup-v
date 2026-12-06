private boolean findMatch(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes) {
    return findMatch(start, nodes);
}

private boolean findMatch(Node node, @Nullable NodeIterator<Node> nodes) {
    return findMatch(node, nodes, false);
}

private boolean findMatch(Node node, @Nullable NodeIterator<Node> nodes, boolean reset) {
    for (; node != null; node = next(node)) {
        if (nodes != null) {
            nodes.restart(node);
            if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : node;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private boolean findMatchAny(Element context, Element subject) {
    Node start = first(subject);
    if (start == null) return false;
    @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
    try {
        return findMatch(start, nodes);
    } finally {
        if (nodes != null) NodeIterPool.release(nodes);
        // cached matches are only valid for this starting element
        evaluator.reset();
    }
}

private boolean findMatchAny(Element context, Element subject, boolean reset) {
    Node start = first(subject);
    if (start == null) return false;
    @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
    try {
        return findMatch(start, nodes, reset);
    } finally {
        if (nodes != null) NodeIterPool.release(nodes);
        // cached matches are only valid for this starting element
        evaluator.reset();
    }
}

private Node first(Element subject) {
    if (!startsAtSibling) {
        Node child = subject.firstChild();
        return descend && child != null ? subject : child;
    }
    return nextSiblingOnly || !descend && !wantsNodes ? subject.nextElementSibling() : subject.nextSibling();
}

private Node next(Node start) {
    if (nextSiblingOnly || descend && !startsAtSibling) return null;
    return startsAtSibling && !descend && !wantsNodes ? start.nextElementSibling() : start.nextSibling();
}

private boolean shouldReset() {
    return false;
}

private boolean shouldResetOnMatch() {
    return false;
}

@Override
boolean matchesAny(Element context, Element subject) {
    if (web) {
        subject = documentElementOrSelf(subject); // use the document element when testing :has() on a Document
        if (subject == null) return false;
    }
    if (!web) context = subject;
    for (int i = 0; i < traversals.size(); i++) {
        if (traversals.get(i).matchesAny(context, subject)) return true;
    }
    return false;
}