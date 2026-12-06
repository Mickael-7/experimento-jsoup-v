// Extrair Função
private boolean processAsHtml(Token t, HtmlTreeBuilder tb) {
    return tb.state().process(t, tb);
}

private boolean processAsHtmlForEndTag(Token t, HtmlTreeBuilder tb) {
    return processAsHtml(t, tb);
}

private boolean processAsHtmlForStartTag(Token t, HtmlTreeBuilder tb) {
    return processAsHtml(t, tb);
}

// Decompor Condicional
private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    if (t.type == Token.TokenType.StartTag) {
        return startTagAnythingElse(t, tb);
    } else if (t.type == Token.TokenType.EndTag) {
        return endTagAnythingElse(t, tb);
    } else {
        return tb.process(t);
    }
}

private boolean startTagAnythingElse(Token t, HtmlTreeBuilder tb) {
    if (tb.inTableScope(t.asStartTag().normalName())) {
        return tb.process(t, InTable);
    } else {
        return tb.process(t);
    }
}

private boolean endTagAnythingElse(Token t, HtmlTreeBuilder tb) {
    if (tb.inTableScope(t.asEndTag().normalName())) {
        return tb.process(t, InTable);
    } else {
        return tb.process(t);
    }
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private boolean exitTableBody(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("tbody") && !tb.inTableScope("thead") && !tb.inTableScope("tfoot")) {
        tb.error(this);
        return false;
    }
    tb.clearStackToTableBodyContext();
    tb.processEndTag(tb.currentElement().normalName()); // tbody, tfoot, thead
    return tb.process(t);
}

// Extrair Função (continuação)
private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    switch (name) {
        case "a":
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
            break;
        // ...
    }
    return true;
}

// Extrair Função (continuação)
private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();

    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        // ...
    }
    return true;
}

// Extrair Função (continuação)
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
            return anythingElse(t, tb);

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

boolean process(Token t, HtmlTreeBuilder tb) {
    switch (tb.state()) {
        case Initial:
            return Initial.process(t, tb);
        case BeforeHtml:
            return BeforeHtml.process(t, tb);
        case BeforeHead:
            return BeforeHead.process(t, tb);
        case InHead:
            return InHead.process(t, tb);
        case AfterHead: