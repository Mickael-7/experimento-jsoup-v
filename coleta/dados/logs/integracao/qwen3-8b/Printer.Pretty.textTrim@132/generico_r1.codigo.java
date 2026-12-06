    int textTrim(TextNode node, int options) {
        if (!isBlockEl(node.parentNode)) return options;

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