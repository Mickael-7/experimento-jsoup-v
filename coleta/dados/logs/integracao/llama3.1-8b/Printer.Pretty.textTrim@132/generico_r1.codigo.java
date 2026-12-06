private static final int LEADING_WHITESPACE = Entities.TrimLeading;
private static final int TRAILING_WHITESPACE = Entities.TrimTrailing;

private int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return options; // don't trim inline, whitespace significant

    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    if (!shouldTrimLeading(prev, node)) {
        options = options & ~LEADING_WHITESPACE;
    }

    if (!shouldTrimTrailing(next, node)) {
        options = options & ~TRAILING_WHITESPACE;
    }

    return options;
}

private boolean shouldTrimLeading(@Nullable Node prev, @Nullable TextNode node) {
    return prev == null || !(prev instanceof TextNode) && shouldIndent(prev);
}

private boolean shouldTrimTrailing(@Nullable Node next, @Nullable TextNode node) {
    if (next == null) return true;
    if (!(next instanceof TextNode)) return shouldIndent(next);
    TextNode nextTextNode = (TextNode) next;
    return !StringUtil.isWhitespace(nextTextNode.nodeValue().codePointAt(0));
}