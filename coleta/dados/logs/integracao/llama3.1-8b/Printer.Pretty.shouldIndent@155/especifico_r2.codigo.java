private boolean isBlockElement(Node node) {
    return node != null && (node instanceof Element && node.isBlock() ||
        (!node.tag().isKnownTag() && (node.parentNode instanceof Document || hasChildBlocks((Element) node))));
}

private boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

private static final int maxScan = 5;

private boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

private boolean isBlankText(Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private boolean isRootOrPreserveWhitespace(Node node) {
    return node == null || node == root || preserveWhitespace || isBlankText(node);
}

private boolean shouldIndentElement(Element element) {
    return isBlockElement(element) ||
        (isBlockElement(element.previousSibling()) && !element.tag().isKnownTag());
}

private boolean hasNonBlockParent(Element element) {
    return !isBlockElement(element.parentNode);
}

private boolean shouldIndentTextNode(TextNode textNode) {
    return textNode.previousSibling() != null || textNode.nextSibling() != null;
}

private boolean shouldIndent(Node node) {
    if (isRootOrPreserveWhitespace(node)) return false;
    if (node instanceof Element) {
        Element element = (Element) node;
        return shouldIndentElement(element) ||
            (hasNonBlockParent(element) && !element.tag().is(Tag.InlineContainer) && !hasNonTextNodes(element));
    } else if (node instanceof TextNode) {
        return shouldIndentTextNode((TextNode) node);
    }
    return false;
}

private boolean isBlockElement(Node node) {
    return node != null && (node instanceof Element && node.isBlock() ||
        (!node.tag().isKnownTag() && (node.parentNode instanceof Document || hasChildBlocks((Element) node))));
}

private boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

private static final int maxScan = 5;

private boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

private boolean isBlankText(Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private boolean shouldIndent(Node node) {
    if (isRootOrPreserveWhitespace(node)) return false;
    if (node instanceof Element) {
        Element element = (Element) node;
        if (isBlockElement(element)) return true;
        if (hasNonBlockParent(element) && !element.tag().is(Tag.InlineContainer) && !hasNonTextNodes(element)) return true;
        if (isBlockElement(element.previousSibling()) && !element.tag().isKnownTag()) return true;
    } else if (node instanceof TextNode) {
        return shouldIndentTextNode((TextNode) node);
    }
    return false;
}

private boolean isRootOrPreserveWhitespace(Node node) {
    return node == null || node == root || preserveWhitespace || isBlankText(node);
}

private boolean shouldIndentTextNode(TextNode textNode) {
    return textNode.previousSibling() != null || textNode.nextSibling() != null;
}

private boolean isBlockElement(Node node) {
    return node != null && (node instanceof Element && node.isBlock() ||
        (!node.tag().isKnownTag() && (node.parentNode instanceof Document || hasChildBlocks((Element) node))));
}

private boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

private static final int maxScan = 5;

private boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

private boolean isBlankText(Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private boolean isRootOrPreserveWhitespace(Node node) {
    return node == null || node == root || preserveWhitespace || isBlankText(node);
}

private boolean shouldIndent(Node node) {
    if (isRootOrPreserveWhitespace(node)) return false;
    if (node instanceof Element) {
        if (isBlockElement(node)) return true;
        if (hasNonBlockParent(node) && !node.tag().is(Tag.InlineContainer) && !hasNonTextNodes(node)) return true;
        if (isBlockElement(node.previousSibling()) && !node.tag().isKnownTag()) return true;
    } else if (node instanceof TextNode) {
        return node.previousSibling() != null || node.nextSibling() != null;
    }
    return false;
}

private boolean isBlockElement(Node node) {
    return node != null && (node instanceof Element && node.isBlock() ||
        (!node.tag().isKnownTag() && (node.parentNode instanceof Document || hasChildBlocks((Element) node))));
}

private boolean hasNonBlockParent(Element element) {
    return !isBlockElement(element.parentNode);
}

private boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}