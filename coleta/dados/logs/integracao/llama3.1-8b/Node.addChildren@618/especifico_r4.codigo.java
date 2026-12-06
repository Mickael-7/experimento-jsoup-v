protected void addChildren(int index, Node... children) {
    Validate.notNull(children);
    if (children.length == 0) return;
    validateChildren(children);

    final List<Node> nodes = ensureChildNodes();
    assert this instanceof Element;
    Element parent = (Element) this;

    for (Node child : children) {
        child.setParentNodeUnchecked(parent);
        nodes.add(index, child);
        child.setSiblingIndex(index);
        index++;
    }
    if (parent.hasValidChildren())
        parent.reindexChildren(index);
}