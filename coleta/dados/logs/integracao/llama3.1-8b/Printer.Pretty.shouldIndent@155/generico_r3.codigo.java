private boolean shouldIndent(Node node) {
    return shouldIndentImpl(node, 0);
}

private boolean shouldIndentImpl(Node node, int depth) {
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

private boolean shouldIndentImpl(Node node, int depth, boolean checkPreviousSibling) {
    if (node == null || node == root || preserveWhitespace || isBlankText(node))
        return false;
    if (isBlockEl(node))
        return true;

    if (checkPreviousSibling) {
        Node prevSib = previousNonblank(node);
        if (isBlockEl(prevSib)) return true;
    }

    Element parent = node.parentNode;
    if (!isBlockEl(parent) || parent.tag().is(Tag.InlineContainer) || !hasNonTextNodes(parent))
        return false;

    return true;
}

void addHead(Element el, int depth) {
    if (shouldIndentImpl(el, depth))
        indent(depth);
    super.addHead(el, depth);
    if (tagIs(Tag.PreserveWhitespace, el)) preserveWhitespace = true;
}

void addText(TextNode node, int textOptions, int depth) {
    if (!preserveWhitespace) {
        textOptions |= Entities.Normalise;
        textOptions = textTrim(node, textOptions);

        if (!node.isBlank() && isBlockEl(node.parentNode) && shouldIndentImpl(node, depth))
            indent(depth);
    }

    super.addText(node, textOptions, depth);
}