void addText(TextNode node, int textOptions, int depth) {
    int options = Entities.ForText | textOptions;
    options = textTrim(node, options);
    if (!preserveWhitespace) {
        options |= Entities.Normalise;

        if (!node.isBlank() && isBlockEl(node.parentNode) && shouldIndent(node))
            indent(depth);
    }

    Entities.escape(accum, node.coreValue(), settings, options);
}

int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return options; // don't trim inline, whitespace significant
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    // if previous is not an inline element
    if (!(prev instanceof Element && !isBlockEl(prev))) {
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

private boolean shouldIndentNode(Node node) {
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

private boolean isBlockEl(Node node) {
    if (node == null) return false;
    if (node instanceof Element) {
        Element el = (Element) node;
        if (el.nameIs("br")) return true; // give <br> a newline; actually an inline tag
        return el.isBlock() ||
            (!el.tag.isKnownTag() && (el.parentNode instanceof Document || hasChildBlocks(el)));
    }

    return false;
}

private int getTrimOptions() {
    return Entities.TrimLeading | Entities.TrimTrailing;
}

private boolean shouldIndentTextNode(Node node) {
    if (node == null || node == root || preserveWhitespace || isBlankText(node))
        return false;
    if (node instanceof TextNode) {
        return node.previousSibling() != null || node.nextSibling() != null;
    }
    return true;
}

private boolean hasNonTextNodes(Element el) {
    Node child = el.firstChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (!(child instanceof TextNode)) return true;
        child = child.nextSibling();
    }
    return false;
}

private int maxScan = 5;

private Node previousNonblank(Node node) {
    Node prev = node.previousSibling();
    while (isBlankText(prev)) prev = prev.previousSibling();
    return prev;
}

private Node nextNonBlank(@Nullable Node node) {
    while (isBlankText(node)) node = node.nextSibling();
    return node;
}

private boolean isBlankText(@Nullable Node node) {
    return node instanceof TextNode && ((TextNode) node).isBlank();
}

private boolean tagIs(int option, @Nullable Node node) {
    return node instanceof Element && ((Element) node).tag.is(option);
}

private boolean shouldIndent(Node node) {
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

private boolean shouldIndent(PrettyNode node) {
    return shouldIndentNode(node) || shouldIndentTextNode(node);
}

private boolean hasChildBlocks(Element el) {
    Element child = el.firstElementChild();
    for (int i = 0; i < maxScan && child != null; i++) {
        if (child.isBlock() || !child.tag.isKnownTag()) return true;
        child = child.nextElementSibling();
    }
    return false;
}

void addHead(Element el, int depth) {
    if (shouldIndent(el))
        indent(depth);
    super.addHead(el, depth);
    if (tagIs(Tag.PreserveWhitespace, el)) preserveWhitespace = true;
}

void addTail(Element el, int depth) {
    if (shouldIndent(nextNonBlank(el.firstChild())))
        indent(depth);
    super.addTail(el, depth);

    // clear the preserveWhitespace if this element is not, and there are none on the stack above
    if (preserveWhitespace && el.tag.is(Tag.PreserveWhitespace)) {
        for (Element parent = el.parent(); parent != null; parent = parent.parent()) {
            if (parent.tag().preserveWhitespace()) return; // keep
        }
        preserveWhitespace = false;
    }
}

int textTrim(TextNode node, int textOptions) {
    if (!isBlockEl(node.parentNode)) return textOptions; // don't trim inline, whitespace significant
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    // if previous is not an inline element
    if (!(prev instanceof Element && !isBlockEl(prev))) {
        // if there is no previous sib; or not a text node and should be indented
        if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev))
            return textOptions | Entities.TrimLeading;
    }

    if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
        return textOptions | Entities.TrimTrailing;
    } else { // trim trailing whitespace if the next non-empty TextNode has leading whitespace
        next = nextNonBlank(next);
        if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0)))
            return textOptions | Entities.TrimTrailing;
    }

    return textOptions;
}

boolean shouldIndent(@Nullable Node node) {
    return shouldIndentNode(node) || shouldIndentTextNode(node);
}

int textTrim(TextNode node, int options) {
    if (!isBlockEl(node.parentNode)) return options; // don't trim inline, whitespace significant
    Node prev = node.previousSibling();
    Node next = node.nextSibling();

    // if previous is not an inline element
    if (!(prev instanceof Element && !isBlockEl(prev))) {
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

void addText(TextNode node, int textOptions, int depth) {
    int options = Entities.ForText | textOptions;
    options = textTrim(node, options);
    if (!preserveWhitespace) {
        options |= Entities.Normalise;

        if (!node.isBlank() && isBlockEl(node.parentNode) && shouldIndent(node))
            indent(depth);
    }

    Entities.escape(accum, node.coreValue(), settings, options);
}