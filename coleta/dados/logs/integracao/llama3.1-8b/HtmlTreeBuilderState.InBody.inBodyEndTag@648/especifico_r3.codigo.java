private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    return inBodyEndTagAdoptState1(t, tb);
}

private boolean inBodyEndTagAdoptState1(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;
    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    for (int outer = 0; outer < 8; outer++) {
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null)
            return anyOtherEndTag(t, tb);

        int formatPos = tb.getStack().lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }

        if (tb.currentElement() != formatEl)
            tb.error(this);

        Element furthestBlock = null;
        int blockPos = formatPos + 1;
        for (; blockPos < tb.getStack().size(); blockPos++) {
            Element el = tb.getStack().get(blockPos);
            if (isSpecial(el)) {
                furthestBlock = el;
                break;
            }
        }

        if (furthestBlock == null) {
            while (tb.currentElement() != formatEl)
                tb.pop();
            tb.pop();
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        Element commonAncestor = tb.getStack().get(formatPos - 1);

        Element bookmark = formatEl;
        Element lastNode = furthestBlock;
        int inner = 0;

        for (int nodePos = blockPos - 1; ; nodePos--) {
            inner++;
            Element node = tb.getStack().get(nodePos);
            if (node == formatEl) break;

            if (inner > 3)
                tb.removeFromActiveFormattingElements(node);
            if (!tb.isInActiveFormattingElements(node)) {
                tb.removeFromStack(node);
                continue;
            }

            Element replacement = tb.recreateElement(node);
            tb.replaceActiveFormattingElement(node, replacement);
            tb.getStack().set(nodePos, replacement);
            node = replacement;

            if (lastNode == furthestBlock)
                bookmark = node;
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

private boolean inBodyEndTagAdoptState2(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;
    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    for (int outer = 0; outer < 8; outer++) {
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null)
            return anyOtherEndTag(t, tb);

        int formatPos = tb.getStack().lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }

        if (tb.currentElement() != formatEl)
            tb.error(this);

        Element furthestBlock = null;
        int blockPos = formatPos + 1;
        for (; blockPos < tb.getStack().size(); blockPos++) {
            Element el = tb.getStack().get(blockPos);
            if (isSpecial(el)) {
                furthestBlock = el;
                break;
            }
        }

        if (furthestBlock == null) {
            while (tb.currentElement() != formatEl)
                tb.pop();
            tb.pop();
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        Element commonAncestor = tb.getStack().get(formatPos - 1);

        Element bookmark = formatEl;
        Element lastNode = furthestBlock;
        int inner = 0;

        for (int nodePos = blockPos - 1; ; nodePos--) {
            inner++;
            Element node = tb.getStack().get(nodePos);
            if (node == formatEl) break;

            if (inner > 3)
                tb.removeFromActiveFormattingElements(node);
            if (!tb.isInActiveFormattingElements(node)) {
                tb.removeFromStack(node);
                continue;
            }

            Element replacement = tb.recreateElement(node);
            tb.replaceActiveFormattingElement(node, replacement);
            tb.getStack().set(nodePos, replacement);
            node = replacement;

            if (lastNode == furthestBlock)
                bookmark = node;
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

private boolean inBodyEndTagAdoptState3(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;
    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    for (int outer = 0; outer < 8; outer++) {
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null)
            return anyOtherEndTag(t, tb);

        int formatPos = tb.getStack().lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }

        if (tb.currentElement() != formatEl)
            tb.error(this);

        Element furthestBlock = null;
        int blockPos = formatPos + 1;
        for (; blockPos < tb.getStack().size(); blockPos++) {
            Element el = tb.getStack().get(blockPos);
            if (isSpecial(el)) {
                furthestBlock = el;
                break;
            }
        }

        if (furthestBlock == null) {
            while (tb.currentElement() != formatEl)
                tb.pop();
            tb.pop();
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        Element commonAncestor = tb.getStack().get(formatPos - 1);

        Element bookmark = formatEl;
        Element lastNode = furthestBlock;
        int inner = 0;

        for (int nodePos = blockPos - 1; ; nodePos--) {
            inner++;
            Element node = tb.getStack().get(nodePos);
            if (node == formatEl) break;

            if (inner > 3)
                tb.removeFromActiveFormattingElements(node);
            if (!tb.isInActiveFormattingElements(node)) {
                tb.removeFromStack(node);
                continue;
            }

            Element replacement = tb.recreateElement(node);
            tb.replaceActiveFormattingElement(node, replacement);
            tb.getStack().set(nodePos, replacement);
            node = replacement;

            if (lastNode == furthestBlock)
                bookmark = node;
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

private boolean inBodyEndTagAdoptState4(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;
    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    for (int outer = 0; outer < 8; outer++) {
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null)
            return anyOtherEndTag(t, tb);

        int formatPos = tb.getStack().lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }

        if (tb.currentElement() != formatEl)
            tb.error(this);

        Element furthestBlock = null;
        int blockPos = formatPos + 1;
        for (; blockPos < tb.getStack().size(); blockPos++) {
            Element el = tb.getStack().get(blockPos);
            if (isSpecial(el)) {
                furthestBlock = el;
                break;
            }
        }

        if (furthestBlock == null) {
            while (tb.currentElement() != formatEl)
                tb.pop();
            tb.pop();
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        Element commonAncestor = tb.getStack().get(formatPos - 1);

        Element bookmark = formatEl;
        Element lastNode = furthestBlock;
        int inner = 0;

        for (int nodePos = blockPos - 1; ; nodePos--) {
            inner++;
            Element node = tb.getStack().get(nodePos);
            if (node == formatEl) break;

            if (inner > 3)
                tb.removeFromActiveFormattingElements(node);
            if (!tb.isInActiveFormattingElements(node)) {
                tb.removeFromStack(node);
                continue;
            }

            Element replacement = tb.recreateElement(node);
            tb.replaceActiveFormattingElement(node, replacement);
            tb.getStack().set(nodePos, replacement);
            node = replacement;

            if (lastNode == furthestBlock)
                bookmark = node;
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

private boolean inBodyEndTagAdoptState5(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;
    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    for (int outer = 0; outer < 8; outer++) {
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null)
            return anyOtherEndTag(t, tb);

        int formatPos = tb.getStack().lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }

        if (tb.current