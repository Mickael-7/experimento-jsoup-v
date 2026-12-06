protected void addChildren(int index, Node... children) {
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

    for (Node child : children) {
        child.setParentNodeUnchecked(parent);
    }
    nodes.addAll(index, Arrays.asList(children));
    // detaching incoming siblings may have invalidated the unchanged prefix
    if (parent.hasValidChildren())
        parent.reindexChildren(index);
}

private void addChildren(Node... children) {
    // appending only assigns new indexes; existing siblings do not move
    validateChildren(children);

    final List<Node> nodes = ensureChildNodes();
    assert this instanceof Element;
    Element parent = (Element) this;

    for (Node child : children) {
        child.setParentNodeUnchecked(parent);
    }
    nodes.addAll(0, Arrays.asList(children));
    // detaching incoming siblings may have invalidated the unchanged prefix
    if (parent.hasValidChildren())
        parent.reindexChildren(0);
}