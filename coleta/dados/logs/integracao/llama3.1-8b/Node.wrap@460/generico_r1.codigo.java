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
        //noinspection ForLoopReplaceableByForEach (beacuse it allocates an Iterator which is wasteful here)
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

    // Create a new class to handle wrapping children
    NodeWrapper wrapper = new NodeWrapper(this, wrap, wrapChildren);
    wrapper.wrapChildren();

    return this;
}

// New class to handle wrapping children
private class NodeWrapper {
    private final Node node;
    private final Element wrap;
    private final List<Node> wrapChildren;

    public NodeWrapper(Node node, Element wrap, List<Node> wrapChildren) {
        this.node = node;
        this.wrap = wrap;
        this.wrapChildren = wrapChildren;
    }

    public void wrapChildren() {
        for (Node child : wrapChildren) {
            if (child.parentNode != null)
                child.parentNode.removeChild(child);
        }

        wrap.addChildren(wrapChildren.toArray(new Node[0]));
    }
}