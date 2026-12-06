private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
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

        // 4.9: Let (target, refNode) be the adjusted insertion location given (commonAncestor, null).
        // steps 4.15–4.16 (remove lastNode, then insert if valid) are in insertAdopted
        tb.insertAdopted(tb.currentElement(), furthestBlock);
        // 4.10: Create a replacement for formattingElement, with furthestBlock as the intended parent.
        Element replacement = tb.recreateElement(formatEl);
        // 4.11: Append all children of furthestBlock to the new element.
        replacement.appendChildren(furthestBlock.childNodes());
        // 4.12: Append that new element to furthestBlock.
        furthestBlock.appendChild(replacement);
        // 4.13: Replace formattingElement at the bookmark.
        tb.replaceFormattingElement(formatEl, replacement, tb.currentElement());
        // 4.14: Remove formattingElement from the stack and insert the replacement immediately below furthestBlock.
        tb.removeFromStack(formatEl);
        tb.insertOnStackAfter(furthestBlock, replacement);
    }
    return true;
}

private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    // 5: Let subject be token's tag name.
    String subject = t.asEndTag().normalName;

    // 5.1: If subject is not a formatting element, then return false.
    if (!tb.inScope(subject)) {
        tb.error(this);
        return false;
    }

    // 5.2: Pop all the elements from the stack until an element that is either a formatting element or a special element is found.
    ArrayList<Element> stack = tb.getStack();
    while (stack.size() > 0) {
        Element el = stack.get(stack.size() - 1);
        if (isSpecial(el) || tb.inScope(subject)) {
            break;
        }
        tb.pop();
    }

    // 5.3: If the current node is not a formatting element, then it is the target node.
    Element target = tb.currentElement();

    // 5.4: Pop all the elements from the stack until an element that is either a formatting element or the target node is found.
    while (stack.size() > 0) {
        Element el = stack.get(stack.size() - 1);
        if (tb.inScope(subject) || el == target) {
            break;
        }
        tb.pop();
    }

    // 5.5: If the target node is not the current node, then report a parse error.
    if (tb.currentElement() != target) {
        tb.error(this);
    }

    // 5.6: Remove all the elements from the stack that are between the target node and the furthest special node.
    while (stack.size() > 0) {
        Element el = stack.get(stack.size() - 1);
        if (isSpecial(el)) {
            break;
        }
        tb.pop();
    }

    // 5.7: If the current node is a formatting element, then report a parse error.
    if (tb.currentElementIs(subject)) {
        tb.error(this);
    }

    // 5.8: Pop the target node from the stack.
    tb.pop();

    return true;
}