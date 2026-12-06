private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();

    if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
        return inBodyEndTagAdoption(t, tb);
    } else if (inSorted(name, Constants.InBodyEndClosers)) {
        if (!tb.inScope(name)) {
            // nothing to close
            tb.error(this);
            return false;
        } else {
            tb.generateImpliedEndTags();
            if (!tb.currentElementIs(name))
                tb.error(this);
            tb.popStackToClose(name);
        }
    } else if (inSorted(name, Constants.InBodyStartApplets)) {
        if (!tb.inScope("name")) {
            if (!tb.inScope(name)) {
                tb.error(this);
                return false;
            }
            tb.generateImpliedEndTags();
            if (!tb.currentElementIs(name))
                tb.error(this);
            tb.popStackToClose(name);
            tb.clearFormattingElementsToLastMarker();
        }
    } else {
        return anyOtherEndTag(t, tb);
    }
    return true;
}

private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
    // 1: Let subject be token's tag name.
    String subject = t.asEndTag().normalName;

    // 2: Pop a matching current node if it is not in the list of active formatting elements.
    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    // 3–4.2: Repeat up to eight times.
    for (int outer = 0; outer < 8; outer++) {
        // 4.3: Find the last matching formattingElement after the last marker; otherwise handle any other end tag.
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null)
            return anyOtherEndTag(t, tb);

        // 4.4: If formattingElement is not on the stack, remove it from the formatting list and return.
        ArrayList<Element> stack = tb.getStack();
        int formatPos = stack.lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }
        // 4.5: If formattingElement is not in scope, report a parse error and return.
        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }
        // 4.6: If formattingElement is not the current node, report a parse error but continue.
        if (tb.currentElement() != formatEl)
            tb.error(this);

        // 4.7: Let furthestBlock be the topmost special node below formattingElement.
        Element furthestBlock = null;
        int blockPos = formatPos + 1;
        for (; blockPos < stack.size(); blockPos++) {
            Element el = stack.get(blockPos);
            if (isSpecial(el)) {
                furthestBlock = el;
                break;
            }
        }

        // 4.8: Without a furthestBlock, pop through formattingElement, remove its formatting entry, and return.
        if (furthestBlock == null) {
            while (tb.currentElement() != formatEl)
                tb.pop();
            tb.pop();
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        // 4.9: Let commonAncestor be the element immediately above formattingElement on the stack.
        if (formatPos == 0) {
            tb.error("No open parent element for misnested <%s>", formatEl.tagName());
            return true;
        }
        Element commonAncestor = stack.get(formatPos - 1);

        // 4.10: Let a bookmark note the position of formattingElement in the formatting list.
        // initially it marks formatEl's slot; if moved in 4.13.7, it marks the gap after the new node, retaining the element keeps that position stable when earlier entries are removed
        Element bookmark = formatEl;
        Element lastNode = furthestBlock;
        int inner = 0;

        // 4.13: While true:
        // walking backwards by index preserves the predecessor when the current entry is removed
        for (int nodePos = blockPos - 1; ; nodePos--) {
            // 4.13.1: Increment innerLoopCounter by 1.
            inner++;
            // 4.13.2: Let node be the element immediately above node in the stack.
            if (nodePos < 0 || nodePos >= stack.size()) {
                tb.error("Formatting element <%s> is no longer open during recovery", formatEl.tagName());
                return true;
            }
            Element node = stack.get(nodePos);
            // 4.13.3: If node is formattingElement, then break.
            if (node == formatEl) break;

            // 4.13.4: After three iterations, remove node from the formatting list if present.
            if (inner > 3)
                tb.removeFromActiveFormattingElements(node);
            // 4.13.5: If node is not in the formatting list, remove it from the stack and continue.
            if (!tb.isInActiveFormattingElements(node)) {
                tb.removeFromStack(node);
                continue;
            }

            // 4.13.6: Create a replacement for node and replace its entries in both lists.
            Element replacement = tb.recreateElement(node);
            tb.replaceActiveFormattingElement(node, replacement);
            stack.set(nodePos, replacement);
            node = replacement;

            // 4.13.7: If lastNode is furthestBlock, move the bookmark to immediately after the new node.
            if (lastNode == furthestBlock)
                bookmark = node;
            // 4.13.8: Append lastNode to node.
            node.appendChild(lastNode);
            // 4.13.9: Set lastNode to node.
            lastNode = node;
        }

        // 4.14: Let (target, refNode) be the adjusted insertion location given (commonAncestor, null).
        // steps 4.15–4.16 (remove lastNode, then insert if valid) are in insertAdopted
        tb.insertAdopted(lastNode, commonAncestor);
        // 4.17: Create a replacement for formattingElement, with furthestBlock as the intended parent.
        Element replacement = tb.recreateElement(formatEl);
        // 4.18: Append all children of furthestBlock to the new element.
        replacement.appendChildren(furthestBlock.childNodes());
        // 4.19: Append that new element to furthestBlock.
        furthestBlock.appendChild(replacement);
        // 4.20: Replace formattingElement at the bookmark.
        tb.replaceFormattingElement(formatEl, replacement, bookmark);
        // 4.21: Remove formattingElement from the stack and insert the replacement immediately below furthestBlock.
        tb.removeFromStack(formatEl);
        tb.insertOnStackAfter(furthestBlock, replacement);
    }
    return true;
}

private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    final String name = t.asEndTag().normalName; // case insensitive search - goal is to preserve output case, not for the parse to be case sensitive
    final ArrayList<Element> stack = tb.getStack();

    // deviate from spec slightly to speed when super deeply nested
    Element elFromStack = tb.getFromStack(name);
    if (elFromStack == null) {
        tb.error(this);
        return false;
    }

    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element node = stack.get(pos);
        if (node.nameIs(name)) {
            tb.generateImpliedEndTags(name);
            if (!tb.currentElementIs(name))
                tb.error(this);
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

private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    if (name.equals("a")) {
        if (tb.getActiveFormattingElement("a") != null) {
            tb.error(this);
            tb.processEndTag("a");

            // still on stack?
            Element remainingA = tb.getFromStack("a");
            if (remainingA != null) {
                tb.removeFromActiveFormattingElements(remainingA);
                tb.removeFromStack(remainingA);
            }
        }
        tb.reconstructFormattingElements();
        el = tb.insertElementFor(startTag);
        tb.pushActiveFormattingElements(el);
    } else if (name.equals("span")) {
        // same as final else, but short circuits lots of checks
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    } else if (name.equals("li")) {
        tb.framesetOk(false);
        stack = tb.getStack();
        for (int i = stack.size() - 1; i > 0; i--) {
            el = stack.get(i);
            if (el.nameIs("li")) {
                tb.processEndTag("li");
                break;
            }
            if (isSpecial(el) && !inSorted(el.normalName(), Constants.InBodyStartLiBreakers))
                break;
        }
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
    } else if (name.equals("html")) {
        tb.error(this);
        if (tb.onStack("template")) return false; // ignore
        // otherwise, merge attributes onto real html (if present)
        stack = tb.getStack();
        if (stack.size() > 0) {
            Element html = tb.getStack().get(0);
            mergeAttributes(startTag, html);
        }
    } else if (name.equals("body")) {
        tb.error(this);
        stack = tb.getStack();
        if (stack.size() < 2 || !stack.get(1).nameIs("body") || tb.onStack("template")) {
            return false; // ignore
        } else {
            tb.framesetOk(false);
            // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
            Element body = tb.getFromStack("body");
            if (body != null) mergeAttributes(startTag, body);
        }
    } else if (name.equals("frameset")) {
        tb.error(this);
        stack = tb.getStack();
        if (stack.size() < 2 || !stack.get(1).nameIs("body")) {
            return false; // ignore
        } else if (!tb.framesetOk()) {
            return false; // ignore frameset
        } else {
            Element second = stack.get(1);
            if (second.parent() != null)
                second.remove();
            // pop up to html element
            while (stack.size() > 1)
                stack.remove(stack.size() - 1);
            tb.insertElementFor(startTag);
            tb.transition(InFrameset);
        }
    } else if (name.equals("form")) {
        if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
            tb.error(this);
            return