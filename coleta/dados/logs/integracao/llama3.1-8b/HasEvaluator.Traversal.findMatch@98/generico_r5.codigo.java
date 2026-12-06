private boolean findMatch(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes) {
    return findMatchInternal(context, subject, start, nodes, false);
}

private boolean findMatchInternal(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes, boolean skipSubject) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (!skipSubject) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private boolean findMatchInternal(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes, boolean skipSubject, boolean skipSubjectChildren) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (skipSubject) nodes.next(); // search the whole tree, excluding the subject
            if (skipSubjectChildren) nodes.next(); // search the whole tree, excluding the subject and its children
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private @Nullable Node first(Element subject) {
    if (!startsAtSibling) {
        Node child = subject.firstChild();
        return descend && child != null ? subject : child;
    }
    return nextSiblingOnly || !descend && !wantsNodes ? subject.nextElementSibling() : subject.nextSibling();
}

private @Nullable Node next(Node start) {
    if (nextSiblingOnly || descend && !startsAtSibling) return null;
    return startsAtSibling && !descend && !wantsNodes ? start.nextElementSibling() : start.nextSibling();
}