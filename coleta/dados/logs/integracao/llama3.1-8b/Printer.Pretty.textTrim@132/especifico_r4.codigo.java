void addText(TextNode textNode, int textOptions, int depth) {
    if (!preserveWhitespace) {
        textOptions = entitiesForText(textNode, textOptions);
        if (shouldIndent(textNode))
            indent(depth);
    }

    super.addText(textNode, textOptions, depth);
}

int entitiesForText(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return options; // don't trim inline, whitespace significant
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    if (!isInline(prev)) {
        if (prev == null || !isText(prev)) {
            options |= Entities.TrimLeading;
        }
    }

    if (!isInline(next)) {
        options |= Entities.TrimTrailing;
    } else {
        if (isText(next) && StringUtil.isWhitespace(next.nodeValue().codePointAt(0)))
            options |= Entities.TrimTrailing;
    }

    return options;
}

boolean isInline(@Nullable Node node) {
    return node != null && (isBlockEl(node) || isInlineContainer(node));
}

boolean isText(@Nullable Node node) {
    return node != null && node instanceof TextNode;
}

boolean isInlineContainer(@Nullable Node node) {
    if (node == null) return false;
    if (node instanceof Element) {
        Element el = (Element) node;
        return el.tag().isKnownTag() && el.tag().isInlineContainer();
    }

    return false;
}

int textTrim(TextNode node, int options) {
    return entitiesForText(node, options);
}

boolean shouldIndent(@Nullable Node node) {
    if (node == null || node == root || preserveWhitespace || isBlankText(node))
        return false;
    if (isBlockEl(node))
        return true;

    Node prevSib = previousNonblank(node);
    if (isBlockEl(prevSib)) return true;

    Element parent = node.parentNode;
    if (!isBlockEl(parent) || parent.tag().isInlineContainer() || !hasNonTextNodes(parent))
        return false;

    return prevSib == null ||
        (!isText(prevSib) &&
            (isBlockEl(prevSib) || !(prevSib instanceof Element)));
}

boolean isBlockEl(@Nullable Node node) {
    return node != null && (isBlockElement(node) || isTagPreserveWhitespace(node));
}

boolean isBlockElement(@Nullable Node node) {
    if (node == null) return false;
    if (node instanceof Element) {
        Element el = (Element) node;
        if (el.nameIs("br")) return true; // give <br> a newline; actually an inline tag
        return el.isBlock() || !el.tag().isKnownTag();
    }

    return false;
}

boolean isTagPreserveWhitespace(@Nullable Node node) {
    if (node == null) return false;
    if (node instanceof Element) {
        Element el = (Element) node;
        return el.tag().is(Tag.PreserveWhitespace);
    }

    return false;
}