class Printer extends Pretty {
    boolean preserveWhitespace = false;

    Printer(Node root, QuietAppendable accum, OutputSettings settings) {
        super(root, accum, settings);

        // check if there is a pre on stack
        for (Node node = root; node != null; node = node.parentNode()) {
            if (tagIs(Tag.PreserveWhitespace, node)) {
                preserveWhitespace = true;
                break;
            }
        }
    }

    private boolean shouldIndent(Element el) {
        return shouldIndent(el, false);
    }

    private boolean shouldIndent(Element el, boolean parentIsBlock) {
        if (el.tag().is(Tag.PreserveWhitespace)) {
            return true;
        }
        if (el.tag().is(Tag.InlineContainer) || !hasNonTextNodes(el) || !parentIsBlock) {
            return false;
        }
        if (previousNonblank(el) == null) {
            return true;
        }
        return isBlockEl(previousNonblank(el));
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

    private boolean hasChildBlocks(Element el) {
        Element child = el.firstElementChild();
        for (int i = 0; i < maxScan && child != null; i++) {
            if (child.isBlock() || !child.tag.isKnownTag()) return true;
            child = child.nextElementSibling();
        }
        return false;
    }

    private static boolean hasNonTextNodes(Element el) {
        Node child = el.firstChild();
        for (int i = 0; i < maxScan && child != null; i++) {
            if (!(child instanceof TextNode)) return true;
            child = child.nextSibling();
        }
        return false;
    }

    private static @Nullable Node previousNonblank(Node node) {
        Node prev = node.previousSibling();
        while (isBlankText(prev)) prev = prev.previousSibling();
        return prev;
    }

    private static boolean isBlankText(@Nullable Node node) {
        return node instanceof TextNode && ((TextNode) node).isBlank();
    }

    private static boolean tagIs(int option, @Nullable Node node) {
        return node instanceof Element && ((Element) node).tag.is(option);
    }
}

static class Pretty extends Printer {
    Pretty(Node root, QuietAppendable accum, OutputSettings settings) {
        super(root, accum, settings);
    }

    @Override
    void addHead(Element el, int depth) {
        if (shouldIndent(el))
            indent(depth);
        super.addHead(el, depth);
        if (tagIs(Tag.PreserveWhitespace, el)) preserveWhitespace = true;
    }

    @Override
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

    @Override
    void addNode(LeafNode node, int depth) {
        if (shouldIndent(node))
            indent(depth);
        super.addNode(node, depth);
    }

    @Override
    void addText(TextNode node, int textOptions, int depth) {
        if (!preserveWhitespace) {
            textOptions |= Entities.Normalise;
            textOptions = textTrim(node, textOptions);

            if (!node.isBlank() && isBlockEl(node.parentNode) && shouldIndent(node))
                indent(depth);
        }

        super.addText(node, textOptions, depth);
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

    boolean shouldIndent(Node node) {
        return shouldIndent(node, false);
    }

    private boolean shouldIndent(Node node, boolean parentIsBlock) {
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
}

static class Outline extends Pretty {
    Outline(Node root, QuietAppendable accum, OutputSettings settings) {
        super(root, accum, settings);
    }

    @Override
    boolean isBlockEl(@Nullable Node node) {
        return node != null;
    }

    @Override
    boolean shouldIndent(@Nullable Node node) {
        if (node == null || node == root || preserveWhitespace || isBlankText(node))
            return false;
        if (node instanceof TextNode) {
            return node.previousSibling() != null || node.nextSibling() != null;
        }
        return true;
    }
}