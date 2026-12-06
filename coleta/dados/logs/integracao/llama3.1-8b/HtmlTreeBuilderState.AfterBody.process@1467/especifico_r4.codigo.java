private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    String name = startTag.normalName();
    if (name.equals("html")) {
        tb.insertElementFor(startTag);
        return true;
    } else if (name.equals("body")) {
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
        return true;
    } else if (name.equals("frameset")) {
        tb.insertElementFor(startTag);
        return true;
    } else if (inSorted(name, InBodyStartToHead)) {
        tb.error(this);
        return false;
    } else {
        return startTag(name, startTag, tb);
    }
}

private boolean startTag(String name, Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (inSorted(name, Constants.InBodyStartPreListing)) {
        tb.insertElementFor(startTag);
        tb.tokeniser.ignoreLeadingLf();
        tb.framesetOk(false);
        return true;
    } else if (inSorted(name, Constants.DdDt)) {
        tb.framesetOk(false);
        ArrayList<Element> stack = tb.getStack();
        for (int i = stack.size() - 1; i > 0; i--) {
            Element el = stack.get(i);
            if (inSorted(el.normalName(), Constants.DdDt)) {
                tb.processEndTag(el.normalName());
                break;
            }
            if (isSpecial(el) && !inSorted(el.normalName(), Constants.InBodyStartLiBreakers))
                break;
        }
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        return true;
    } else if (inSorted(name, Constants.InBodyStartPClosers)) {
        if (tb.inButtonScope("p")) tb.processEndTag("p");
        tb.insertElementFor(startTag);
        return true;
    } else if (inSorted(name, Constants.InBodyStartApplets)) {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        tb.insertMarkerToFormattingElements();
        tb.framesetOk(false);
        return true;
    } else if (inSorted(name, Constants.InBodyStartMedia)) {
        tb.insertEmptyElementFor(startTag);
        return true;
    } else if (inSorted(name, Constants.InBodyStartDrop)) {
        tb.error(this);
        return false;
    } else {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        return true;
    }
}

private boolean processEndTag(String name, HtmlTreeBuilder tb) {
    if (inSorted(name, Constants.InCellNames)) {
        if (!tb.inTableScope(name)) {
            tb.error(this);
            tb.transition(InRow); // might not be in scope if empty: <td /> and processing fake end tag
            return false;
        }
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
        tb.clearFormattingElementsToLastMarker();
        tb.transition(InRow);
        return true;
    } else if (inSorted(name, Constants.InCellBody)) {
        tb.error(this);
        return false;
    } else if (inSorted(name, Constants.InCellTable)) {
        if (!tb.inTableScope(name)) {
            tb.error(this);
            return false;
        }
        closeCell(tb);
        return true;
    } else {
        return anythingElse(name, tb);
    }
}

private boolean anythingElse(String name, HtmlTreeBuilder tb) {
    if (inSorted(name, Constants.InBodyEndClosers)) {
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
        return false;
    }
}

private boolean closeCell(HtmlTreeBuilder tb) {
    if (tb.inTableScope("td"))
        tb.processEndTag("td");
    else
        tb.processEndTag("th"); // only here if th or td in scope
    return true;
}

private boolean processWithFosterInserts(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    String data = t.asCharacter().getData();
    if (!StringUtil.isBlank(data)) {
        tb.insertCharacterNode(t.asCharacter());
    }
    return true;
}

private boolean exitTableBody(Token t, HtmlTreeBuilder tb) {
    if (!(tb.inTableScope("tbody") || tb.inTableScope("thead") || tb.inTableScope("tfoot"))) {
        // frag case
        tb.error(this);
        return false;
    }
    tb.clearStackToTableBodyContext();
    tb.processEndTag(tb.currentElement().normalName()); // tbody, tfoot, thead
    return tb.process(t);
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    return tb.process(t, InBody);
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
            // 4.13.3