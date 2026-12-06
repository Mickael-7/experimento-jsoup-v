private boolean shouldIndent(Node node) {
    return shouldIndentNode(node, root);
}

private boolean shouldIndentNode(Node node, Node root) {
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

private boolean isBlockEl(Node node) {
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
static private final int maxScan = 5;

private boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

private Node previousNonblank(Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

private boolean isBlankText(Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private boolean tagIs(int option, Node node) {
    return node instanceof Element && ((Element) node).tag.is(option);
}