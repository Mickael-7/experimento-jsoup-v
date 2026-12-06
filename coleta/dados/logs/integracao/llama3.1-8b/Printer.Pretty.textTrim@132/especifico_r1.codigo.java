void addText(TextNode node, int textOptions, int depth) {
    if (!preserveWhitespace) {
        textOptions = textTrim(node, textOptions);

        if (!node.isBlank() && isBlockEl(node.parentNode) && shouldIndent(node))
            indent(depth);
    }

    super.addText(node, textOptions, depth);
}

private int textTrim(TextNode node, int options) {
    int textOptions = options;
    if (!isBlockEl(node.parentNode)) return textOptions; // don't trim inline, whitespace significant

    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev))
        textOptions |= Entities.TrimLeading;

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        textOptions |= Entities.TrimTrailing;
    } else { // trim trailing whitespace if the next non-empty TextNode has leading whitespace
        next = nextNonBlank(next);
        if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0)))
            textOptions |= Entities.TrimTrailing;
    }

    return textOptions;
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

private static final int maxScan = 5;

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

private int textTrim(TextNode node, int options) {
    return extractOption(Entities.TrimLeading, !isBlockEl(node.parentNode) || node.previousSibling() != null || node.previousSibling() instanceof TextNode && shouldIndent(node.previousSibling()));
        ) ||
           extractOption(Entities.TrimTrailing, node.nextSibling() == null || !(node.nextSibling() instanceof TextNode) || shouldIndent(node.nextSibling()) || node.nextSibling() instanceof TextNode && StringUtil.isWhitespace(node.nextSibling().nodeValue().codePointAt(0)));
}

private boolean shouldIndent(@Nullable Node node) {
    return shouldIndent0(node) && node != null && node.parentNode != null && isBlockEl(node.parentNode) && (!isBlockEl(node) || node.previousSibling() == null || !(node.previousSibling() instanceof TextNode));
}

private boolean shouldIndent0(@Nullable Node node) {
    return node != null && node != root && !preserveWhitespace && !isBlankText(node);
}

private boolean isBlockEl(@Nullable Node node) {
    return node instanceof Element && ((Element) node).isBlock() || (!node.tag().isKnownTag() && (node.parentNode instanceof Document || hasChildBlocks((Element) node)));
}

private static boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

private static boolean isBlankText(@Nullable Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private static boolean tagIs(int option, @Nullable Node node) {
    return node instanceof Element && ((Element) node).tag.is(option);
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

private static @Nullable Node previousNonblank(Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

private static @Nullable Node nextNonBlank(@Nullable Node node) {
    while (isBlankText(node)) node = node.nextSibling();
    return node;
}

private static boolean isBlockEl(@Nullable Node node) {
    return node instanceof Element && ((Element) node).isBlock();
}

private int textTrim(TextNode node, int options) {
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev))
        options |= Entities.TrimLeading;

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        options |= Entities.TrimTrailing;
    } else { // trim trailing whitespace if the next non-empty TextNode has leading whitespace
        next = nextNonBlank(next);
        if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0)))
            options |= Entities.TrimTrailing;
    }

    return options;
}

private boolean shouldIndent(@Nullable Node node) {
    return shouldIndent0(node) && node != null && node.parentNode != null && isBlockEl(node.parentNode) && (!isBlockEl(node) || node.previousSibling() == null || !(node.previousSibling() instanceof TextNode));
}

private boolean shouldIndent0(@Nullable Node node) {
    return node != null && node != root && !preserveWhitespace && !isBlankText(node);
}

private boolean isBlockEl(@Nullable Node node) {
    return node instanceof Element && ((Element) node).isBlock();
}

private static boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

private static boolean isBlankText(@Nullable Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private static boolean tagIs(int option, @Nullable Node node) {
    return node instanceof Element && ((Element) node).tag.is(option);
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