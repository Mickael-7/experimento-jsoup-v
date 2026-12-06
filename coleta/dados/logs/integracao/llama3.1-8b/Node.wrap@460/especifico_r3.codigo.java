/**
 * Wrap the supplied HTML around this node.

 @param html HTML to wrap around this node, e.g. {@code <div class="head"></div>}. Can be arbitrarily deep. If
 the input HTML does not parse to a result starting with an Element, this will be a no-op.
 @return this node, for chaining.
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
    return this;
}

// New private methods to extract logic
private void wrapNode(Node wrapNode, Element parentNode) {
    if (parentNode != null)
        parentNode.replaceChild(this, wrapNode);
    wrapNode.addChildren(this);
}

private void addRemainder(Node remainder, Element wrapNode) {
    if (remainder.parentNode != null)
        remainder.parentNode.removeChild(remainder);
    wrapNode.after(remainder);
}

private Element getDeepChild(Element el) {
    Element child = el.firstElementChild();
    while (child != null) {
        el = child;
        child = child.firstElementChild();
    }
    return el;
}

// Refactored wrap method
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
    wrapNode(wrap, parentNode);
    deepest.addChildren(this); // side effect of tricking wrapChildren to lose first

    // remainder (unbalanced wrap, like <div></div><p></p> -- The <p> is remainder
    if (wrapChildren.size() > 0) {
        for (int i = 0; i < wrapChildren.size(); i++) {
            Node remainder = wrapChildren.get(i);
            // if no parent, this could be the wrap node, so skip
            if (wrap == remainder)
                continue;

            addRemainder(remainder, wrap);
        }
    }
    return this;
}

// New private method to extract logic
private void wrapNode(Node wrapNode, Element parentNode) {
    if (parentNode != null)
        parentNode.replaceChild(this, wrapNode);
    wrapNode.addChildren(this);
}

// Refactored wrap method
public Node wrap(String html) {
    // ... (rest of the method remains the same)
    wrapNode(wrap, parentNode);
    // ... (rest of the method remains the same)
}

// New private methods to extract logic
private void addRemainder(Node remainder, Element wrapNode) {
    if (remainder.parentNode != null)
        remainder.parentNode.removeChild(remainder);
    wrapNode.after(remainder);
}

private Element getDeepChild(Element el) {
    Element child = el.firstElementChild();
    while (child != null) {
        el = child;
        child = child.firstElementChild();
    }
    return el;
}

// Refactored wrap method
public Node wrap(String html) {
    // ... (rest of the method remains the same)
    addRemainder(remainder, wrap);
    // ... (rest of the method remains the same)
}

// Refactored wrap method
public Node wrap(String html) {
    // ... (rest of the method remains the same)
    getDeepChild(wrap);
    // ... (rest of the method remains the same)
}