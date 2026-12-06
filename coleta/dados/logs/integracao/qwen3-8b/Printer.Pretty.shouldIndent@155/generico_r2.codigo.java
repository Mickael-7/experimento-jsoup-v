    @Override
    boolean shouldIndent(@Nullable Node node) {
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

        Node parentNode = textNode.parentNode;
        if (!isBlockEl(parentNode)) {
            return false;
        }

        Node prevSibling = textNode.previousSibling();
        if (prevSibling == null || !(prevSibling instanceof TextNode) && shouldIndent(prevSibling)) {
            return true;
        }

        return false;
    }