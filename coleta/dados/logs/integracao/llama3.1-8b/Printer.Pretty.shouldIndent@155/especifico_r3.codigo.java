void shouldIndent(Node node) {
    if (node == null || node == root || preserveWhitespace || isBlankText(node))
        return false;
    if (node instanceof Element) {
        Element el = (Element) node;
        if (el.tag().is(Tag.Inline) || !el.isBlock()) {
            return false;
        }
    }

    if (isBlockEl(node)) {
        return true;
    }

    Element parent = node.parentNode;
    if (!isBlockEl(parent) || parent.tag().is(Tag.InlineContainer) || !hasNonTextNodes(parent))
        return false;

    Node prevSib = previousNonblank(node);
    if (prevSib != null && isBlockEl(prevSib)) {
        return true;
    }

    return false;
}

private boolean isBlockEl(Node node) {
    if (node == null) return false;
    if (node instanceof Element) {
        Element el = (Element) node;
        if (el.nameIs("br")) return true; // give <br> a newline; actually an inline tag
        return el.isBlock() || (!el.tag().isKnownTag() && (el.parentNode instanceof Document || hasChildBlocks(el)));
    }

    return false;
}

private boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag().isKnownTag()) return true;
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

private Node previousNonblank(Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

private boolean isBlankText(Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private boolean tagIs(int option, Node node) {
    return node instanceof Element && ((Element) node).tag().is(option);
}

private boolean isBlockElWithParent(Node node) {
    Element parent = node.parentNode;
    return parent != null && (parent instanceof Element && ((Element) parent).isBlock() || parent.tag().is(Tag.Block));
}

private boolean isInlineEl(Node node) {
    return node instanceof Element && ((Element) node).tag().is(Tag.Inline);
}

void addHead(Element el, int depth) {
    if (shouldIndent(el))
        indent(depth);
    if (tagIs(Tag.PreserveWhitespace, el))
        preserveWhitespace = true;
    super.addHead(el, depth);
}

void addTail(Element el, int depth) {
    if (shouldIndent(nextNonBlank(el.firstChild())))
        indent(depth);
    super.addTail(el, depth);

    // clear the preserveWhitespace if this element is not, and there are none on the stack above
    if (preserveWhitespace && el.tag().is(Tag.PreserveWhitespace)) {
        for (Element parent = el.parent(); parent != null; parent = parent.parent()) {
            if (parent.tag().preserveWhitespace()) return; // keep
        }
        preserveWhitespace = false;
    }
}

void addNode(LeafNode node, int depth) {
    if (shouldIndent(node))
        indent(depth);
    super.addNode(node, depth);
}

void addText(TextNode node, int textOptions, int depth) {
    if (!preserveWhitespace) {
        textOptions |= Entities.Normalise;
        textOptions = textTrim(node, textOptions);

        if (!node.isBlank() && isBlockElWithParent(node.parentNode) && shouldIndent(node))
            indent(depth);
    }

    super.addText(node, textOptions, depth);
}

int textTrim(TextNode node, int options) {
    if (!isInlineEl(node.parentNode)) return options; // don't trim inline, whitespace significant
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    // if previous is not an inline element
    if (!(prev instanceof Element && isInlineEl(prev))) {
        // if there is no previous sib; or not a text node and should be indented
        if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev))
            options |= Entities.TrimLeading;
    }

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        options |= Entities.TrimTrailing;
    } else { // trim trailing whitespace if the next non-empty TextNode has leading whitespace
        next = nextNonBlank(next);
        if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0)))
            options |= Entities.TrimTrailing;
    }

    return options;
}