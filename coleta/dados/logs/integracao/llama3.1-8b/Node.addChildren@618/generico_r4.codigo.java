protected void addChildren(int index, Node... children) {
    validateChildren(children);

    final List<Node> nodes = ensureChildNodes();
    assert this instanceof Element;
    Element parent = (Element) this;

    if (index > nodes.size()) {
        // append
        parent.addChildren(children);
    } else {
        // insert
        parent.replaceChildren(index, children);
    }
}

protected void replaceChildren(int index, Node... children) {
    validateChildren(children);

    final List<Node> nodes = ensureChildNodes();
    assert this instanceof Element;
    Element parent = (Element) this;

    if (index >= nodes.size()) {
        // append
        parent.addChildren(children);
    } else {
        // replace
        nodes.subList(index, nodes.size()).clear();
        nodes.addAll(index, Arrays.asList(children));
    }
}

protected void replaceChild(Node out, Node in) {
    Validate.isTrue(out.parentNode == this);
    Validate.notNull(in);
    if (out == in) return; // no-op self replacement

    Element parent = (Element) this;
    validateChild(in);
    in.setParentNodeUnchecked(parent);

    final int index = out.siblingIndex();
    parent.replaceChildren(index, in);
}