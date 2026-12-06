protected void addChildren(Node... children) {
    addChildren(0, children);
}

protected void addChildren(int index, Node... children) {
    // appending only assigns new indexes; existing siblings do not move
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

private void validateChildren(Node[] children) {
    Validate.notNull(children);
    for (Node child : children) {
        Validate.notNull(child, "Array must not contain any null objects");
        if (child.parentNode == null) {
            Validate.isTrue(this instanceof Document || this == child);
        } else {
            Validate.isTrue(child.parentNode == this, "Child must be a descendant of this Node.");
        }
    }
}

private void validateChildren(Node child) {
    Validate.isFalse(child == this, CycleError);
    if (child.childNodeSize() == 0) return;

    for (Node ancestor = parentNode; ancestor != null; ancestor = ancestor.parentNode)
        Validate.isFalse(ancestor == child, CycleError);
}

protected Node[] childNodesAsArray() {
    return ensureChildNodes().toArray(new Node[0]);
}

protected void replaceChild(Node out, Node in) {
    Validate.isTrue(out.parentNode == this);
    Validate.notNull(in);
    if (out == in) return; // no-op self replacement

    Element parent = (Element) this;
    validateChild(in);
    in.setParentNodeUnchecked(parent);

    final int index = out.siblingIndex();
    ensureChildNodes().set(index, in);
    in.setSiblingIndex(index);
    out.parentNode = null;

    parent.childNodes.incrementMod(); // as mod count not changed in set(), requires explicit update, to invalidate the child element cache
}

protected void reparentChild(Node child) {
    child.setParentNode(this);
}

protected void addChildren(int index, Node... children) {
    // appending only assigns new indexes; existing siblings do not move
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

private void addSiblingHtml(int index, String html) {
    Validate.notNull(html);
    Validate.notNull(parentNode);

    Element context = parentNode instanceof Element ? (Element) parentNode : null;
    List<Node> nodes = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    parentNode.addChildren(index, nodes.toArray(new Node[0]));
}