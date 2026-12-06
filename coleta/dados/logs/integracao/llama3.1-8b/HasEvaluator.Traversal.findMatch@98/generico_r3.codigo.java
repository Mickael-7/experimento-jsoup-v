private boolean findMatch(Element context, Element subject, Node start, NodeIterator<Node> nodes) {
    if (!nodes.hasNext()) {
        return evaluator.matches(context, start, subject);
    }

    Node candidate = nodes.next();
    return candidate != null && evaluator.matches(context, candidate, subject);
}