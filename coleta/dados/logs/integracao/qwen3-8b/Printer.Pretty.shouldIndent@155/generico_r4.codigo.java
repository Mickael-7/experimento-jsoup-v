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

        Node parentNode = textNode.parentNode;
        if (!isBlockEl(parentNode)) {
            return false;
        }

        Node prevSibling = textNode.previousSibling();
        Node nextSibling = textNode.nextSibling();

        if (prevSibling == null || !(prevSibling instanceof TextNode) && shouldIndent(prevSibling)) {
            return true;
        }

        if (nextSibling == null || !(nextSibling instanceof TextNode) && shouldIndent(nextSibling)) {
            return true;
        }

        Node nextNonBlank = nextNonBlank(nextSibling);
        if (nextNonBlank instanceof TextNode && StringUtil.isWhitespace(nextNonBlank.nodeValue().codePointAt(0))) {
            return true;
        }

        return false;
    }