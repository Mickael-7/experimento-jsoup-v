private boolean findMatch(Element context, Element subject, Node start, NodeIterator<Node> nodes) {
    nodes.restart(start);
    if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
    return findNodes(context, subject, nodes);
}

private boolean findNodes(Element context, Element subject, NodeIterator<Node> nodes) {
    for (; nodes.hasNext(); nodes.next()) {
        Node candidate = nodes.current();
        if (evaluator.matches(context, candidate, subject)) return true;
    }
    return false;
}