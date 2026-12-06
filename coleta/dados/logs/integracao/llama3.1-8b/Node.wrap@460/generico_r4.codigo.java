/**
 * Wrap the supplied HTML around this node.

 * @param html HTML to wrap around this node, e.g. {@code <div class="head"></div>}. Can be arbitrarily deep. If
 * the input HTML does not parse to a result starting with an Element, this will be a no-op.
 * @return this node, for chaining.
 */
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

    // new method to perform actual wrapping
    wrapAround(this, wrap, wrapChildren.subList(1, wrapChildren.size()));
    return this;
}

/**
 * Wrap the supplied nodes around the specified node.

 * @param node node to wrap around
 * @param wrap wrap node
 * @param remainders remaining nodes to wrap around
 */
private void wrapAround(Node node, Element wrap, List<Node> remainders) {
    if (wrap == null || remainders == null || remainders.isEmpty()) return;

    // Check if the wrap node has a parent
    if (wrap.parentNode != null) {
        // If the wrap node has a parent, remove the wrap node from its parent
        wrap.parentNode.removeChild(wrap);
    }

    // Move the wrap node to the node's parent
    wrap.parentNode = (Element) node.parentNode;

    // Re-index the wrap node's children to make room for the remainders
    wrap.reindexChildren(node.siblingIndex());

    // Add the remainders to the wrap node
    wrap.addChildren(node.siblingIndex(), remainders.toArray(new Node[0]));

    // Update the node's parent and sibling index
    node.parentNode = wrap;
    node.siblingIndex = 0;
}