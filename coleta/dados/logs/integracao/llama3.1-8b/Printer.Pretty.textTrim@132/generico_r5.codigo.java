private static int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return options; // don't trim inline, whitespace significant

    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    // if previous is not an inline element
    if (!(prev instanceof Element && !isBlockEl(prev))) {
        // if there is no previous sib; or not a text node and should be indented
        if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev)) {
            options |= Entities.TrimLeading;
        }
    }

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        options |= Entities.TrimTrailing;
    } else { // trim trailing whitespace if the next non-empty TextNode has leading whitespace
        next = nextNonBlank(next);
        if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0))) {
            options |= Entities.TrimTrailing;
        }
    }

    return options;
}

private static int trimLeading(TextNode node) {
    return node.previousSibling() == null || !(node.previousSibling() instanceof TextNode) ? Entities.TrimLeading : 0;
}

private static int trimTrailing(TextNode node) {
    Node next = node.nextSibling();
    return next == null || !(next instanceof TextNode) || shouldIndent(next) ? Entities.TrimTrailing : 0;
}