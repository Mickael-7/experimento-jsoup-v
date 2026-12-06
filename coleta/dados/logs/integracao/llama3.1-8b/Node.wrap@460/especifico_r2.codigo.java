/**
 * Wrap the supplied HTML around this node.

 @param html HTML to wrap around this node, e.g. {@code <div class="head"></div>}. Can be arbitrarily deep. If
 the input HTML does not parse to a result starting with an Element, this will be a no-op.
 @return this node, for chaining.
 */
public Node wrap(String html) {
    Validate.notEmpty(html);

    return wrapInternal(html, parentNode);
}

private Node wrapInternal(String html, @Nullable Element context) {
    if (context == null) context = this instanceof Element ? (Element) this : null;

    List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    Node wrapNode = wrapChildren.get(0);
    if (!(wrapNode instanceof Element)) return this; // nothing to wrap with; noop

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

private Element getDeepChild(Element el) {
    Element child = el.firstElementChild();
    while (child != null) {
        el = child;
        child = child.firstElementChild();
    }
    return el;
}

private static final String CycleError = "Cannot add a node here because it would create a cycle.";

/**
 * Checks that the child is neither this node nor an ancestor of this node.
 */
private void validateChild(Node child) {
    Validate.isFalse(child == this, CycleError);
    if (child.childNodeSize() == 0) return;

    for (Node ancestor = parentNode; ancestor != null; ancestor = ancestor.parentNode)
        Validate.isFalse(ancestor == child, CycleError);
}

/**
 * Checks every child before reparenting any of them.
 */
private void validateChildren(Node[] children) {
    Validate.notNull(children);
    for (Node child : children) {
        Validate.notNull(child, "Array must not contain any null objects");
        validateChild(child);
    }
}

/**
 * Reparents this node without cycle validation; callers must validate first.
 */
private void setParentNodeUnchecked(Element parentNode) {
    if (this.parentNode != null)
        this.parentNode.removeChild(this);
    this.parentNode = parentNode;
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
    // appending only assigns new indexes; existing siblings do not move
    validateChildren(children);

    final List<Node> nodes = ensureChildNodes();
    assert this instanceof Element;
    Element parent = (Element) this;

    for (Node child: children) {
        child.setParentNodeUnchecked(parent);
        nodes.add(child);
        child.setSiblingIndex(nodes.size()-1);
    }
}

protected void addChildren(int index, Node... children) {
    // todo clean up all these and use the list, not the var array. just need to be careful when iterating the incoming (as we are removing as we go)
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

/**
 * Wrap the supplied HTML around this node.

 @param html HTML to wrap around this node, e.g. {@code <div class="head"></div>}. Can be arbitrarily deep. If
 the input HTML does not parse to a result starting with an Element, this will be a no-op.
 @return this node, for chaining.
 */
public Node wrap(String html) {
    return wrapInternal(html, parentNode);
}

private Node wrapInternal(String html, @Nullable Element context) {
    // ...
}

private Node wrapInternal(String html, @Nullable Element context) {
    if (context == null) {
        context = this instanceof Element ? (Element) this : null;
    }

    List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    Node wrapNode = wrapChildren.get(0);
    if (!(wrapNode instanceof Element)) {
        return this; // nothing to wrap with; noop
    }

    Element wrap = (Element) wrapNode;
    Element deepest = getDeepChild(wrap);
    if (parentNode != null) {
        parentNode.replaceChild(this, wrap);
    }
    deepest.addChildren(this); // side effect of tricking wrapChildren to lose first

    // ...
}

private Node wrapInternal(String html, @Nullable Element context) {
    Validate.notNull(html);
    Validate.notNull(context);

    List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    Node wrapNode = wrapChildren.get(0);
    if (!(wrapNode instanceof Element)) {
        return this; // nothing to wrap with; noop
    }

    Element wrap = (Element) wrapNode;
    Element deepest = getDeepChild(wrap);
    if (parentNode != null) {
        parentNode.replaceChild(this, wrap);
    }
    deepest.addChildren(this); // side effect of tricking wrapChildren to lose first

    // ...
}