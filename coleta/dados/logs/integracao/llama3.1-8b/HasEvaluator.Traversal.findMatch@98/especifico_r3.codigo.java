@Override
public boolean matches(Element root, Element element) {
    if (web) {
        element = documentElementOrSelf(element); // use the document element when testing :has() on a Document
        if (element == null) return false;
    }
    if (!web) root = element;
    for (int i = 0; i < traversals.size(); i++) {
        if (traversals.get(i).matches(root, element)) return true;
    }
    return false;
}

private boolean matchesAny(Element context, Element subject, int i) {
    if (i >= traversals.size()) return false;
    return traversals.get(i).matches(context, subject);
}

private boolean matchesAny(Element context, Element subject) {
    return matchesAny(context, subject, 0);
}

private boolean findMatch(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes, int i) {
    if (i >= traversals.size()) return false;
    return traversals.get(i).findMatch(context, subject, start, nodes);
}

@Override
public boolean matches(Element root, Element element) {
    if (web) {
        element = documentElementOrSelf(element); // use the document element when testing :has() on a Document
        if (element == null) return false;
    }
    if (!web) root = element;
    return matchesAny(root, element);
}

private boolean matchesAny(Element context, Element subject, int i) {
    return findMatch(context, subject, first(context, subject, i), null, i + 1);
}

private boolean findMatch(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes, int i) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (!startsAtSibling(context, i)) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (traversals.get(i).evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private boolean startsAtSibling(Element context, int i) {
    return traversals.get(i).startsAtSibling;
}

private Node first(Element subject, int i) {
    return first(subject, traversals.get(i).startsAtSibling, traversals.get(i).descend, traversals.get(i).nextSiblingOnly, i);
}

private Node first(Element subject, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, int i) {
    if (!startsAtSibling) {
        Node child = subject.firstChild();
        return descend && child != null ? subject : child;
    }
    return nextSiblingOnly || !descend && !traversals.get(i).wantsNodes ? subject.nextElementSibling() : subject.nextSibling();
}

private Node next(Node start, int i) {
    if (traversals.get(i).nextSiblingOnly || traversals.get(i).descend && !traversals.get(i).startsAtSibling) return null;
    return traversals.get(i).startsAtSibling && !traversals.get(i).descend && !traversals.get(i).wantsNodes ? start.nextElementSibling() : start.nextSibling();
}

private Node first(Element subject) {
    return first(subject, traversals.get(0).startsAtSibling, traversals.get(0).descend, traversals.get(0).nextSiblingOnly, 0);
}