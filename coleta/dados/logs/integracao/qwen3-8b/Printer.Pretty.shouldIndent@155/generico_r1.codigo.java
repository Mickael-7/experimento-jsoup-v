    boolean shouldIndent(Node node) {
        if (node == null || node == root || preserveWhitespace || isBlankText(node)) {
            return false;
        }

        if (node instanceof TextNode) {
            return shouldIndentTextNode((TextNode) node);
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

    private boolean shouldIndentTextNode(TextNode textNode) {
        if (textNode.isBlank()) {
            return false;
        }

        Node parent = textNode.parentNode;
        if (!isBlockEl(parent)) {
            return false;
        }

        Node prev = previousNonblank(textNode);
        if (prev == null) {
            return true;
        }

        if (prev instanceof TextNode) {
            return false;
        }

        return true;
    }