private int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return options; // don't trim inline, whitespace significant
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    return trimNode(node, options, prev, next);
}

private int trimNode(Node node, int options, Node prev, Node next) {
    if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev)) {
        options |= Entities.TrimLeading;
    }

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        options |= Entities.TrimTrailing;
    } else {
        next = nextNonBlank(next);
        if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0)))
            options |= Entities.TrimTrailing;
    }

    return options;
}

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

private static boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}
static private final int maxScan = 5;

private static boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

private static @Nullable Node previousNonblank(Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

private static @Nullable Node nextNonBlank(@Nullable Node node) {
    while (isBlankText(node)) node = node.nextSibling();
    return node;
}

private static boolean isBlankText(@Nullable Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private static boolean tagIs(int option, @Nullable Node node) {
    return node instanceof Element && ((Element) node).tag.is(option);
}

private boolean shouldIndentInlineText(TextNode textNode) {
    Element parent = textNode.parentNode;
    if (parent == null) return false;
    if (isBlockEl(parent)) return true;
    Node prevSib = previousNonblank(textNode);
    if (isBlockEl(prevSib)) return true;
    return !isBlockEl(parent) || parent.tag().is(Tag.InlineContainer) || !hasNonTextNodes(parent);
}

@Override
void addText(TextNode textNode, int textOptions, int depth) {
    if (!preserveWhitespace) {
        textOptions |= Entities.Normalise;
        textOptions = trimText(textNode, textOptions);
        if (!isInlineText(textNode) && shouldIndentInlineText(textNode))
            indent(depth);
    }

    super.addText(textNode, textOptions, depth);
}

private int trimText(TextNode node, int options) {
    return trimNode(node, options, node.previousSibling(), node.nextSibling());
}

private boolean isInlineText(TextNode node) {
    return node instanceof TextNode && node.previousSibling() == null && node.nextSibling() == null;
}