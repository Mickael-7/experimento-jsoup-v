    int textTrim(TextNode node, int options) {
        if (!isBlockEl(node.parentNode)) {
            return options;
        }

        Node prev = node.previousSibling();
        Node next = node.nextSibling();

        if (prev == null || !(prev instanceof TextNode) && shouldIndent(prev)) {
            options |= Entities.TrimLeading;
        }

        if (next == null || !(next instanceof TextNode) && shouldIndent(next)) {
            options |= Entities.TrimTrailing;
        } else {
            next = nextNonBlank(next);
            if (next instanceof TextNode && StringUtil.isWhitespace(next.nodeValue().codePointAt(0))) {
                options |= Entities.TrimTrailing;
            }
        }

        return options;
    }

    boolean shouldIndent(@Nullable Node node) {
        if (node == null || node == root || preserveWhitespace || isBlankText(node)) {
            return false;
        }

        if (isBlockEl(node)) {
            return true;
        }

        Node prevSib = previousNonblank(node);
        if (isBlockEl(prevSib)) {
            return true;
        }

        Element parent = (Element) node.parentNode;
        if (!isBlockEl(parent) || parent.tag().is(Tag.InlineContainer) || !hasNonTextNodes(parent)) {
            return false;
        }

        return prevSib == null ||
               (!(prevSib instanceof TextNode) &&
                (isBlockEl(prevSib) || !(prevSib instanceof Element)));
    }

    boolean isBlockEl(@Nullable Node node) {
        if (node == null) {
            return false;
        }

        if (node instanceof Element) {
            Element el = (Element) node;
            if (el.nameIs("br")) {
                return true; // <br> is treated as a block-like element for indentation purposes
            }
            return el.isBlock() || (!el.tag.isKnownTag() && (el.parentNode instanceof Document || hasChildBlocks(el)));
        }

        return false;
    }

    static boolean hasChildBlocks(Element el) {
        Element child = el.firstElementChild();
        for (int i = 0; i < maxScan && child != null; i++) {
            if (child.isBlock() || !child.tag.isKnownTag()) {
                return true;
            }
            child = child.nextElementSibling();
        }
        return false;
    }

    static private final int maxScan = 5;

    static boolean hasNonTextNodes(Element el) {
        Node child = el.firstChild();
        for (int i = 0; i < maxScan && child != null; i++) {
            if (!(child instanceof TextNode)) {
                return true;
            }
            child = child.nextSibling();
        }
        return false;
    }

    static @Nullable Node previousNonblank(Node node) {
        Node prev = node.previousSibling();
        while (isBlankText(prev)) {
            prev = prev.previousSibling();
        }
        return prev;
    }

    static @Nullable Node nextNonBlank(@Nullable Node node) {
        while (isBlankText(node)) {
            node = node.nextSibling();
        }
        return node;
    }

    static boolean isBlankText(@Nullable Node node) {
        return node instanceof TextNode && ((TextNode) node).isBlank();
    }

    static boolean tagIs(int option, @Nullable Node node) {
        return node instanceof Element && ((Element) node).tag.is(option);
    }