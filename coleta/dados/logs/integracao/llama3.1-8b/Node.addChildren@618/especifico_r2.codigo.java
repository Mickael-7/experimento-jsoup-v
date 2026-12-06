protected void addChildren(Node... children) {
    addChildren(0, children);
}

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
        validateChild(child);
    }
}

private void validateChild(Node child) {
    Validate.isFalse(child == this, CycleError);
    if (child.childNodeSize() == 0) return;

    for (Node ancestor = parentNode; ancestor != null; ancestor = ancestor.parentNode)
        Validate.isFalse(ancestor == child, CycleError);
}

private void addSiblingHtml(int index, String html) {
    Validate.notNull(html);
    Validate.notNull(parentNode);

    Element context = parentNode instanceof Element ? (Element) parentNode : null;
    List<Node> nodes = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    addChildren(index, nodes.toArray(new Node[0]));
}

public Node before(Node node) {
    Validate.notNull(node);
    Validate.notNull(parentNode);
    if (node == this) return this;

    // if the incoming node is a sibling of this, remove it first so siblingIndex is correct on add
    if (node.parentNode == parentNode) node.remove();

    addChildren(siblingIndex(), node);
    return this;
}

public Node after(Node node) {
    Validate.notNull(node);
    Validate.notNull(parentNode);
    if (node == this) return this;

    // if the incoming node is a sibling of this, remove it first so siblingIndex is correct on add
    if (node.parentNode == parentNode) node.remove();

    addChildren(siblingIndex() + 1, node);
    return this;
}

public Node wrap(String html) {
    Validate.notEmpty(html);

    // Parse context - parent (because wrapping), this, or null
    Element context =
        parentNode != null && parentNode instanceof Element ? (Element) parentNode :
            this instanceof Element ? (Element) this :
                null;
    List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    Node wrapNode = wrapChildren.get(0);
    if (!(wrapNode instanceof Element)) // nothing to wrap with; noop
        return this;

    Element wrap = (Element) wrapNode;
    Element deepest = getDeepChild(wrap);
    if (parentNode != null)
        parentNode.replaceChild(this, wrap);
    deepest.addChildren(this); // side effect of tricking wrapChildren to lose first

    // remainder (unbalanced wrap, like <div></div><p></p> -- The <p> is remainder
    if (wrapChildren.size() > 0) {
        //noinspection ForLoopReplaceableByForEach (beacause it allocates an Iterator which is wasteful here)
        for (int i = 0; i < wrapChildren.size(); i++) {
            Node remainder = wrapChildren.get(i);
            // if no parent, this could be the wrap node, so skip
            if (wrap == remainder)
                continue;

            if (remainder.parentNode != null)
                remainder.parentNode.removeChild(remainder);
            wrap.after(remainder);
        }
    }
    return this;
}

private static Element getDeepChild(Element el) {
    Element child = el.firstElementChild();
    while (child != null) {
        el = child;
        child = child.firstElementChild();
    }
    return el;
}

private static final String CycleError = "Cannot add a node here because it would create a cycle.";

/** Checks that the child is neither this node nor an ancestor of this node. */
private void validateChild(Node child) {
    Validate.isFalse(child == this, CycleError);
    if (child.childNodeSize() == 0) return;

    for (Node ancestor = parentNode; ancestor != null; ancestor = ancestor.parentNode)
        Validate.isFalse(ancestor == child, CycleError);
}

public Node replaceWith(Node in) {
    Validate.notNull(in);
    if (parentNode == null) parentNode = in.parentNode; // allows old to have been temp removed before replacing
    Validate.notNull(parentNode);
    parentNode.replaceChild(this, in);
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

protected void removeChild(Node out) {
    Validate.isTrue(out.parentNode == this);
    Element el = (Element) this;
    if (el.hasValidChildren()) // can remove by index
        ensureChildNodes().remove(out.siblingIndex);
    else
        ensureChildNodes().remove(out); // iterates, but potentially not every one

    el.invalidateChildren();
    out.parentNode = null;
}

protected void addChildren(Node... children) {
    addChildren(0, children);
}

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
        validateChild(child);
    }
}

private void validateChild(Node child) {
    Validate.isFalse(child == this, CycleError);
    if (child.childNodeSize() == 0) return;

    for (Node ancestor = parentNode; ancestor != null; ancestor = ancestor.parentNode)
        Validate.isFalse(ancestor == child, CycleError);
}

private void addSiblingHtml(int index, String html) {
    Validate.notNull(html);
    Validate.notNull(parentNode);

    Element context = parentNode instanceof Element ? (Element) parentNode : null;
    List<Node> nodes = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    addChildren(index, nodes.toArray(new Node[0]));
}

public Node before(Node node) {
    Validate.notNull(node);
    Validate.notNull(parentNode);
    if (node == this) return this;

    // if the incoming node is a sibling of this, remove it first so siblingIndex is correct on