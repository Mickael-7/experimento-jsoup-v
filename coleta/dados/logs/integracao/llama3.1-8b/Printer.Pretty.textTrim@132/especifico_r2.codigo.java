private static final int MAX_SCAN = 5;

private int getTrimOptionForPreviousTextNode(TextNode node) {
    Node prev = node.previousSibling();
    return prev == null || !(prev instanceof Element && !isBlockEl(prev))
        ? Entities.TrimLeading
        : 0;
}

private int getTrimOptionForNextTextNode(TextNode node) {
    Node next = node.nextSibling();
    return next == null
        ? Entities.TrimTrailing
        : next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0))
            ? Entities.TrimTrailing
            : 0;
}

private int getTrimOptionForNextNonBlankTextNode(TextNode node) {
    Node next = nextNonBlank(node);
    return next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0))
        ? Entities.TrimTrailing
        : 0;
}

private int textTrimForInlineTextNode(TextNode node) {
    return 0;
}

private int textTrimForBlockTextNode(TextNode node) {
    return getTrimOptionForPreviousTextNode(node) | getTrimOptionForNextTextNode(node) | getTrimOptionForNextNonBlankTextNode(node);
}

private int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return textTrimForInlineTextNode(node);
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    if (prev == null || !(prev instanceof Element && !isBlockEl(prev))) {
        if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev))
            options |= Entities.TrimLeading;
    }

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        options |= Entities.TrimTrailing;
    } else {
        options |= getTrimOptionForNextNonBlankTextNode(node);
    }

    return options;
}

private boolean isBlockEl(@Nullable Node node) {
    // ... (mesma implementação)
}

private boolean isInlineContainer(@Nullable Node node) {
    return node instanceof Element && ((Element) node).tag().is(Tag.InlineContainer);
}

private boolean hasNonTextNodes(Element el) {
    // ... (mesma implementação)
}

private boolean hasChildBlocks(Element el) {
    // ... (mesma implementação)
}

private boolean isBlock(@Nullable Node node) {
    return node instanceof Element && ((Element) node).isBlock();
}

private boolean shouldIndentNode(Node node, Node prevSib) {
    return node == null || node == root || preserveWhitespace || isBlankText(node);
}

private boolean shouldIndent(Node node) {
    if (isBlockEl(node)) return true;
    if (isBlockEl(prevSib(node))) return true;
    Element parent = node.parentNode;
    return isInlineContainer(parent) || !isBlockEl(parent) || hasNonTextNodes(parent) || shouldIndentNode(node, prevSib(node));
}

private Node prevSib(@Nullable Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

private int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return textTrimForInlineTextNode(node);
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    if (isPreviousNotInline(prev) && (isPreviousNull(prev) || isPreviousTextNotIndented(prev))) {
        options |= Entities.TrimLeading;
    }

    if (isNextNotTextNode(next) || (isNextTextNode(next) && shouldIndent(next))) {
        options |= Entities.TrimTrailing;
    } else if (isNextTextNode(next) && StringUtil.isWhitespace(next.nodeValue().codePointAt(0))) {
        options |= Entities.TrimTrailing;
    }

    return options;
}

private boolean isPreviousNotInline(Node prev) {
    return prev == null || !(prev instanceof Element && !isBlockEl(prev));
}

private boolean isPreviousNull(Node prev) {
    return prev == null;
}

private boolean isPreviousTextNotIndented(Node prev) {
    return !(prev instanceof TextNode) && shouldIndent(prev);
}

private boolean isNextNotTextNode(Node next) {
    return next == null || !(next instanceof TextNode);
}

private boolean isNextTextNode(Node next) {
    return next instanceof TextNode;
}

private boolean isNextIndented(Node next) {
    return shouldIndent(next);
}