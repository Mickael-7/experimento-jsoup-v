void shouldIndent(Node node) {
    if (node == null || node == root || preserveWhitespace || isBlankText(node))
        return false;

    if (isBlockEl(node)) {
        if (node.parentNode() instanceof Document || hasChildBlocks(node))
            return true;
    } else {
        Node previous = previousNonblank(node);
        if (previous == null)
            return false;

        Element parent = node.parentNode();
        if (!isBlockEl(parent) || parent.tag().is(Tag.InlineContainer) || !hasNonTextNodes(parent))
            return false;

        return !(previous instanceof TextNode) && (isBlockEl(previous) || !(previous instanceof Element));
    }

    return false;
}

boolean isBlockEl(@Nullable Node node) {
    return node != null && (node instanceof Element && ((Element) node).isBlock() ||
        (!((Element) node).tag.isKnownTag() && (node.parentNode() instanceof Document || hasChildBlocks((Element) node))));
}

boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag().isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

static private final int maxScan = 5;

boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

static @Nullable Node previousNonblank(Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

static @Nullable Node nextNonBlank(@Nullable Node node) {
    while (isBlankText(node)) node = node.nextSibling();
    return node;
}

static boolean isBlankText(@Nullable Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

static boolean tagIs(int option, @Nullable Node node) {
    return node instanceof Element && ((Element) node).tag().is(option);
}