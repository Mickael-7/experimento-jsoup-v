/**
 * Trim whitespace from the provided TextNode based on the provided options.
 * 
 * @param node the TextNode to trim
 * @param options the options to trim
 * @return the trimmed options
 */
private int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return options; // don't trim inline, whitespace significant

    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    // if previous is not an inline element
    if (!(prev instanceof Element && !isBlockEl(prev))) {
        // if there is no previous sib; or not a text node and should be indented
        if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev))
            options |= Entities.TrimLeading;
    }

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        options |= Entities.TrimTrailing;
    } else { // trim trailing whitespace if the next non-empty TextNode has leading whitespace
        next = nextNonBlank(next);
        if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0)))
            options |= Entities.TrimTrailing;
    }

    return options;
}

/**
 * Returns true if the provided node should be indented.
 * 
 * @param node the node to check
 * @return true if the node should be indented
 */
private boolean shouldIndent(@Nullable Node node) {
    if (node == null || node == root || preserveWhitespace || isBlankText(node))
        return false;
    if (isBlockEl(node))
        return true;

    Node prevSib = previousNonblank(node);
    if (isBlockEl(prevSib)) return true;

    Element parent = node.parentNode;
    if (!isBlockEl(parent) || parent.tag().is(Tag.InlineContainer) || !hasNonTextNodes(parent))
        return false;

    return prevSib == null ||
        (!(prevSib instanceof TextNode) &&
            (isBlockEl(prevSib) || !(prevSib instanceof Element)));
}

/**
 * Returns true if the provided node is a block element.
 * 
 * @param node the node to check
 * @return true if the node is a block element
 */
private boolean isBlockEl(@Nullable Node node) {
    if (node == null) return false;
    if (node instanceof Element) {
        Element el = (Element) node;
        if (el.nameIs("br")) return true; // give <br> a newline; actually an inline tag
        return el.isBlock() ||
            (!el.tag.isKnownTag() && (el.parentNode instanceof Document || hasChildBlocks(el)));
    }

    return false;
}