private boolean findMatch(Element context, Element subject, Node start, NodeIterator<Node> nodes) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, NodeIterator<Node> nodes, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes) {
    return findMatch(context, subject, start, null, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, evaluator.wantsNodes());
}

private boolean findMatch(Element context, Element subject, Node start) {
    return findMatch(context, subject, start, false, false, false);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling) {
    return findMatch(context, subject, start, startsAtSibling, false, false);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend) {
    return findMatch(context, subject, start, startsAtSibling, descend, false);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes, boolean wantsNodes2) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, evaluator.wantsNodes());
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend) {
    return findMatch(context, subject, start, startsAtSibling, descend, false);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling) {
    return findMatch(context, subject, start, startsAtSibling, false, false);
}

private boolean findMatch(Element context, Element subject, Node start) {
    return findMatch(context, subject, start, false, false, false);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes, null);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, evaluator.wantsNodes());
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes, boolean wantsNodes2, boolean wantsNodes3) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes, boolean wantsNodes2, boolean wantsNodes3, boolean wantsNodes4) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, boolean wantsNodes2, boolean wantsNodes3, boolean wantsNodes4, boolean wantsNodes5) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, boolean wantsNodes2, boolean wantsNodes3, boolean wantsNodes4) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, boolean wantsNodes2, boolean wantsNodes3) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, boolean wantsNodes2) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes, null);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, evaluator.wantsNodes());
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes, boolean wantsNodes2, boolean wantsNodes3, boolean wantsNodes4, boolean wantsNodes5, boolean wantsNodes6) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, boolean wantsNodes2, boolean wantsNodes3, boolean wantsNodes4, boolean wantsNodes5) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, boolean wantsNodes2, boolean wantsNodes3, boolean wantsNodes4, boolean wantsNodes5, boolean wantsNodes6) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes, boolean wantsNodes2, boolean wantsNodes3, boolean wantsNodes4, boolean wantsNodes5) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, NodeIterator<Node> nodes) {
    return findMatch(context, subject, start, nodes, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes, boolean wantsNodes2) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, wantsNodes);
}

private boolean findMatch(Element context, Element subject, Node start, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly) {
    return findMatch(context, subject, start, startsAtSibling, descend, nextSiblingOnly, evaluator.wantsNodes());
}

private boolean findMatch(Element context, Element subject