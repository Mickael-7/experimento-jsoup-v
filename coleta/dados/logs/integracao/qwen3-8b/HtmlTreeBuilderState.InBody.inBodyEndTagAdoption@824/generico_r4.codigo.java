private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;
    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    for (int outer = 0; outer < 8; outer++) {
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null) {
            return anyOtherEndTag(t, tb);
        }

        ArrayList<Element> stack = tb.getStack();
        int formatPos = stack.lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }

        if (tb.currentElement() != formatEl) {
            tb.error(this);
        }

        Element furthestBlock = null;
        int blockPos = formatPos + 1;
        for (; blockPos < stack.size(); blockPos++) {
            Element el = stack.get(blockPos);
            if (isSpecial(el)) {
                furthestBlock = el;
                break;
            }
        }

        if (furthestBlock == null) {
            while (tb.currentElement() != formatEl) {
                tb.pop();
            }
            tb.pop();
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (formatPos == 0) {
            tb.error("No open parent element for misnested <%s>", formatEl.tagName());
            return true;
        }

        Element commonAncestor = stack.get(formatPos - 1);
        Element bookmark = formatEl;
        Element lastNode = furthestBlock;
        int inner = 0;

        for (int nodePos = blockPos - 1; ; nodePos--) {
            inner++;
            if (nodePos < 0 || nodePos >= stack.size()) {
                tb.error("Formatting element <%s> is no longer open during recovery", formatEl.tagName());
                return true;
            }
            Element node = stack.get(nodePos);
            if (node == formatEl) {
                break;
            }

            if (inner > 3) {
                tb.removeFromActiveFormattingElements(node);
            }

            if (!tb.isInActiveFormattingElements(node)) {
                tb.removeFromStack(node);
                continue;
            }

            Element replacement = tb.recreateElement(node);
            tb.replaceActiveFormattingElement(node, replacement);
            stack.set(nodePos, replacement);
            node = replacement;

            if (lastNode == furthestBlock) {
                bookmark = node;
            }
            node.appendChild(lastNode);
            lastNode = node;
        }

        tb.insertAdopted(lastNode, commonAncestor);
        Element replacement = tb.recreateElement(formatEl);
        replacement.appendChildren(furthestBlock.childNodes());
        furthestBlock.appendChild(replacement);
        tb.replaceFormattingElement(formatEl, replacement, bookmark);
        tb.removeFromStack(formatEl);
        tb.insertOnStackAfter(furthestBlock, replacement);
    }
    return true;
}

private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName;
    ArrayList<Element> stack = tb.getStack();
    Element elFromStack = tb.getFromStack(name);
    if (elFromStack == null) {
        tb.error(this);
        return false;
    }

    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element node = stack.get(pos);
        if (node.nameIs(name)) {
            tb.generateImpliedEndTags(name);
            if (!tb.currentElementIs(name)) {
                tb.error(this);
            }
            tb.popStackToClose(name);
            break;
        } else {
            if (isSpecial(node)) {
                tb.error(this);
                return false;
            }
        }
    }
    return true;
}