void shouldIndent(Node node) {
    if (node == null || node == root || preserveWhitespace || isBlankText(node))
        return false;

    return isBlockEl(node) || (node instanceof Element && node.tag().is(Tag.InlineContainer));
}

static boolean isBlockEl(@Nullable Node node) {
    return node instanceof Element && ((Element) node).isBlock();
}

static boolean isInlineContainer(@Nullable Node node) {
    return node instanceof Element && ((Element) node).tag().is(Tag.InlineContainer);
}