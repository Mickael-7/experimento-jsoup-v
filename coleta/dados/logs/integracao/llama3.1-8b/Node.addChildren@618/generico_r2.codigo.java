protected void addChildren(int index, Node... children) {
    Validate.notNull(children);
    if (children.length == 0) return;
    validateChildren(children);

    final List<Node> nodes = ensureChildNodes();
    assert this instanceof Element;
    Element parent = (Element) this;

    // fast path - if used as a wrap (index=0, children = child[0].parent.children - do inplace
    final Node firstParent = children[0].parent();
    if (firstParent != null && firstParent.childNodeSize() == children.length) {
        boolean sameList = true;
        final List<Node> firstParentNodes = firstParent.ensureChildNodes();
        // identity check contents to see if same
        int i = children.length;
        while (i-- > 0) {
            if (children[i] != firstParentNodes.get(i)) {
                sameList = false;
                break;
            }
        }
        if (sameList) { // moving, so OK to empty firstParent and short-circuit
            firstParent.empty();
            nodes.addAll(index, Arrays.asList(children));
            i = children.length;
            while (i-- > 0) {
                children[i].setParentNodeUnchecked(parent);
            }
            if (parent.hasValidChildren())
                parent.reindexChildren(index);
            return;
        }
    }

    // new method to add children at a given index
    addChildrenAtIndex(index, children);
}

private void addChildrenAtIndex(int index, Node... children) {
    Validate.notNull(children);
    if (children.length == 0) return;
    validateChildren(children);

    final List<Node> nodes = ensureChildNodes();
    assert this instanceof Element;
    Element parent = (Element) this;

    // detach incoming nodes
    for (Node child : children) {
        child.setParentNodeUnchecked(parent);
    }
    // insert children at the specified index
    nodes.addAll(index, Arrays.asList(children));
    if (parent.hasValidChildren())
        parent.reindexChildren(index);
}