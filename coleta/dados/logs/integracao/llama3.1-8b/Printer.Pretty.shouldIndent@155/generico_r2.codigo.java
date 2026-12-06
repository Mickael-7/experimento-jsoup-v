private boolean shouldIndent(Node node) {
    return shouldIndentImpl(node) && !preserveWhitespace;
}

private boolean shouldIndentImpl(Node node) {
    return shouldIndentImpl(node, root);
}

private boolean shouldIndentImpl(Node node, Node root) {
    if (node == null || node == root || isBlankText(node))
        return false;

    if (node instanceof TextNode) {
        Node prevSib = node.previousSibling();
        Node nextSib = node.nextSibling();
        return prevSib != null || nextSib != null;
    }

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

private boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

private static final int maxScan = 5;

private boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

private @Nullable Node previousNonblank(Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

private @Nullable Node nextNonBlank(@Nullable Node node) {
    while (isBlankText(node)) node = node.nextSibling();
    return node;
}

private boolean isBlankText(@Nullable Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}