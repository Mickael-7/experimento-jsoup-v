protected void addChildren(int index, Node... children) {
    Validate.notNull(children);
    if (children.length == 0) return;
    validateChildren(children);

    List<Node> nodes = ensureChildNodes();
    Element parent = (Element) this;

    if (index < 0 || index > nodes.size()) {
        throw new IndexOutOfBoundsException("Index must be between 0 and " + nodes.size());
    }

    // fast path - if used as a wrap (index=0, children = child[0].parent.children - do inplace
    Node firstParent = children[0].parent();
    if (firstParent != null && firstParent.childNodeSize() == children.length) {
        boolean sameList = true;
        List<Node> firstParentNodes = firstParent.ensureChildNodes();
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