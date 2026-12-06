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
    return this;
}

private static class NodeUtils {
    // existing code...

    public static Node wrap(Node node, String html) {
        Validate.notNull(node);
        Validate.notEmpty(html);

        // Parse context - parent (because wrapping), this, or null
        Element context =
            node.parentNode != null && node.parentNode instanceof Element ? (Element) node.parentNode :
                node instanceof Element ? (Element) node :
                    null;
        List<Node> wrapChildren = parser(node).parseFragmentInput(html, context, node.baseUri());
        Node wrapNode = wrapChildren.get(0);
        if (!(wrapNode instanceof Element)) // nothing to wrap with; noop
            return node;

        Element wrap = (Element) wrapNode;
        Element deepest = getDeepChild(wrap);
        if (node.parentNode != null)
            node.parentNode.replaceChild(node, wrap);
        deepest.addChildren(node); // side effect of tricking wrapChildren to lose first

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
        return node;
    }

    // existing code...
}

public Node wrap(String html) {
    Validate.notEmpty(html);

    return NodeUtils.wrap(this, html);
}