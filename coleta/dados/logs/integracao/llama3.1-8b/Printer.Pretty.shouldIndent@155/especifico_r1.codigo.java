class Pretty extends Printer {
    // ...

    private boolean shouldIndentElement(Element el) {
        return tagIs(Tag.PreserveWhitespace, el);
    }

    private boolean shouldIndentLeafNode(LeafNode node) {
        return shouldIndent(node);
    }

    private boolean shouldIndentTextNode(TextNode textNode) {
        return !preserveWhitespace && shouldIndent(textNode);
    }

    private void addTextWithIndent(TextNode node, int textOptions, int depth) {
        if (shouldIndentTextNode(node)) {
            indent(depth);
        }
        super.addText(node, textOptions, depth);
    }

    private void addHeadWithIndent(Element el, int depth) {
        if (shouldIndentElement(el)) {
            indent(depth);
        }
        super.addHead(el, depth);
    }

    private void addNodeWithIndent(LeafNode node, int depth) {
        if (shouldIndentLeafNode(node)) {
            indent(depth);
        }
        super.addNode(node, depth);
    }

    @Override
    void addHead(Element el, int depth) {
        addHeadWithIndent(el, depth);
        if (shouldIndentElement(el)) {
            preserveWhitespace = true;
        }
    }

    @Override
    void addTail(Element el, int depth) {
        addTailWithIndent(el, depth);

        // clear the preserveWhitespace if this element is not, and there are none on the stack above
        if (preserveWhitespace && shouldIndentElement(el)) {
            for (Element parent = el.parent(); parent != null; parent = parent.parent()) {
                if (parent.tag().preserveWhitespace()) return; // keep
            }
            preserveWhitespace = false;
        }
    }

    private void addTailWithIndent(Element el, int depth) {
        if (shouldIndent(nextNonBlank(el.firstChild()))) {
            indent(depth);
        }
        super.addTail(el, depth);
    }

    @Override
    void addNode(LeafNode node, int depth) {
        addNodeWithIndent(node, depth);
    }

    @Override
    void addText(TextNode textNode, int textOptions, int depth) {
        addTextWithIndent(textNode, textOptions, depth);
    }

    private void addNodeWithIndentAndPreserveWhitespace(LeafNode node, int depth) {
        if (shouldIndentLeafNode(node)) {
            indent(depth);
        }
        super.addNode(node, depth);
    }

    private void addHeadWithIndentAndPreserveWhitespace(Element el, int depth) {
        if (shouldIndentElement(el)) {
            indent(depth);
        }
        super.addHead(el, depth);
    }

    @Override
    void addHead(Element el, int depth) {
        addHeadWithIndentAndPreserveWhitespace(el, depth);
        if (shouldIndentElement(el)) {
            preserveWhitespace = true;
        }
    }

    @Override
    void addNode(LeafNode node, int depth) {
        addNodeWithIndentAndPreserveWhitespace(node, depth);
    }

    private void addTextWithoutIndent(TextNode node, int textOptions, int depth) {
        super.addText(node, textOptions, depth);
    }

    private void addTextWithTrim(TextNode node, int textOptions, int depth) {
        int options = textTrim(node, textOptions);

        if (!node.isBlank() && isBlockEl(node.parentNode) && shouldIndent(node))
            indent(depth);

        super.addText(node, options, depth);
    }

    @Override
    void addText(TextNode node, int textOptions, int depth) {
        if (!preserveWhitespace) {
            addTextWithTrim(node, textOptions, depth);
        } else {
            addTextWithoutIndent(node, textOptions, depth);
        }
    }
}