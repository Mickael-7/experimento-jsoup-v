private static int textTrim(TextNode node, int textOptions) {
    if (!isBlockEl(node.parentNode)) return textOptions; // don't trim inline, whitespace significant

    int leading = trimLeading(node);
    int trailing = trimTrailing(node);

    return textOptions | leading | trailing;
}

private static int trimLeading(TextNode node) {
    Node prev = node.previousSibling();
    if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev)) {
        return Entities.TrimLeading;
    }
    return 0;
}

private static int trimTrailing(TextNode node) {
    Node next = node.nextSibling();
    if (next == null) {
        return Entities.TrimTrailing;
    }
    if (!(next instanceof TextNode)) {
        return Entities.TrimTrailing;
    }
    if (StringUtil.isWhitespace(next.nodeValue().codePointAt(0))) {
        return Entities.TrimTrailing;
    }
    return 0;
}

private static boolean shouldIndent(Node node) {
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