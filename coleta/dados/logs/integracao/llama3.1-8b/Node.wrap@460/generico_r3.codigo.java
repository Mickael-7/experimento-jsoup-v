/**
 * Wrap the supplied HTML around this node.

 * @param html HTML to wrap around this node, e.g. {@code <div class="head"></div>}. Can be arbitrarily deep. If
 * the input HTML does not parse to a result starting with an Element, this will be a no-op.
 * @return this node, for chaining.
 */
public Node wrap(String html) {
    Validate.notEmpty(html);

    Element context =
        parentNode != null && parentNode instanceof Element ? (Element) parentNode :
            this instanceof Element ? (Element) this :
                null;
    List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    Element wrap = (Element) wrapChildren.get(0);
    if (!(wrap instanceof Element)) // nothing to wrap with; noop
        return this;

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

// Novos métodos
/**
 * Get the deepest Element child of the supplied node.
 * @param el the node to find the deepest child of
 * @return the deepest child Element of the supplied node
 */
private static Element getDeepChild(Element el) {
    Element child = el.firstElementChild();
    while (child != null) {
        el = child;
        child = child.firstElementChild();
    }
    return el;
}