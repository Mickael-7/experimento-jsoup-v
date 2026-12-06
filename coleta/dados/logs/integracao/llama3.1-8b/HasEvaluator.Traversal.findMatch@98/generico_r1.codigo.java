private boolean findMatch(Element context, Element subject, Node start, NodeIterator<Node> nodes) {
    Node current = start;
    while (current != null) {
        if (nodes != null) {
            nodes.restart(current);
            if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
        }
        Node candidate = nodes != null ? nodes.next() : current;
        if (evaluator.matches(context, candidate, subject)) return true;
        current = next(current);
    }
    return false;
}

private @Nullable Node current(Node start) {
    if (nextSiblingOnly || descend && !startsAtSibling) return null;
    return startsAtSibling && !descend && !wantsNodes ? start.nextElementSibling() : start.nextSibling();
}

private @Nullable Node next(Node start) {
    if (nextSiblingOnly || descend && !startsAtSibling) return null;
    return startsAtSibling && !descend && !wantsNodes ? start.nextElementSibling() : start.nextSibling();
}