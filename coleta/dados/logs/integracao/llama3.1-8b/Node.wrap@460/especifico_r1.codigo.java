protected void outerHtmlHead(QuietAppendable accum, Document.OutputSettings out) {
    if (nodeName().isEmpty()) {
        return; // empty name
    }

    if (hasAttributes()) {
        printAttributes(accum, out);
    }

    if (!nodeName().isEmpty()) {
        accum.append("<").append(nodeName());
    }
}

protected void outerHtmlTail(QuietAppendable accum, Document.OutputSettings out) {
    if (!nodeName().isEmpty()) {
        accum.append(">");
    }

    if (hasAttributes()) {
        printAttributes(accum, out);
    }

    if (nodeName().isEmpty()) {
        return; // empty name
    }

    accum.append("</").append(nodeName());
}

protected void printAttributes(QuietAppendable accum, Document.OutputSettings out) {
    if (!hasAttributes()) {
        return;
    }

    final int size = attributes().size();
    for (int i = 0; i < size; i++) {
        if (i > 0) {
            accum.append(" ");
        }

        Attribute attribute = attributes().get(i);
        String key = attribute.getKey();
        if (key.startsWith("abs:")) {
            key = key.substring("abs:".length());
        }

        accum.append(key);
        accum.append("=\"");
        accum.append(escape(attribute.getValue()));
        accum.append("\"");
    }
}

private static String escape(String text) {
    if (text == null) {
        return "null";
    }

    StringBuilder sb = new StringBuilder();
    for (char c : text.toCharArray()) {
        switch (c) {
            case '&':
                sb.append("&amp;");
                break;
            case '<':
                sb.append("&lt;");
                break;
            case '>':
                sb.append("&gt;");
                break;
            case '"':
                sb.append("&quot;");
                break;
            default:
                sb.append(c);
        }
    }
    return sb.toString();
}

public Node wrap(String html) {
    Validate.notEmpty(html);

    // Parse context - parent (because wrapping), this, or null
    Element context =
        parentNode != null && parentNode instanceof Element ? (Element) parentNode :
            this instanceof Element ? (Element) this :
                null;
    List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
    Node wrapNode = wrapChildren.get(0);
    if (!(wrapNode instanceof Element)) // nothing to wrap with; noop
        return this;

    Element wrap = (Element) wrapNode;
    Element deepest = getDeepChild(wrap);
    if (parentNode != null)
        parentNode.replaceChild(this, wrap);
    deepest.addChildren(this); // side effect of tricking wrapChildren to lose first

    // remainder (unbalanced wrap, like <div></div><p></p> -- The <p> is remainder
    if (wrapChildren.size() > 0) {
        //noinspection ForLoopReplaceableByForEach (beacause it allocates an Iterator which is wasteful here)
        for (int i = 0; i < wrapChildren.size(); i++) {
            Node remainder = wrapChildren.get(i);
            // if no parent, this could be the wrap node, so skip
            if (wrap == remainder)
                continue;

            if (remainder.parentNode != null)
                remainder.parentNode.removeChild(remainder);
            wrap.after(remainder);
        }
    }

    return this;
}

public Node unwrap() {
    Validate.notNull(parentNode);
    Node firstChild = firstChild();
    parentNode.addChildren(siblingIndex(), this.childNodesAsArray());
    this.remove();

    return firstChild;
}