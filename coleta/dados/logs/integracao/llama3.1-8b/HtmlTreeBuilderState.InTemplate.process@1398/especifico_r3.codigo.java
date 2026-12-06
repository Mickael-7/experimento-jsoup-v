private boolean inBodyStartTagAdoption(Token t, HtmlTreeBuilder tb) {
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

        // 4.9: Let (target, refNode) be the adjusted insertion location given (commonAncestor, null).
        // steps 4.15–4.16 (remove lastNode, then insert if valid) are in insertAdopted
        tb.insertAdopted(furthestBlock, formatEl);
        // 4.17: Create a replacement for formattingElement, with furthestBlock as the intended parent.
        Element replacement = tb.recreateElement(formatEl);
        // 4.18: Append all children of furthestBlock to the new element.
        replacement.appendChildren(furthestBlock.childNodes());
        // 4.19: Append that new element to furthestBlock.
        furthestBlock.appendChild(replacement);
        // 4.20: Replace formattingElement at the bookmark.
        tb.replaceFormattingElement(formatEl, replacement, formatEl);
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

private void closeCell(HtmlTreeBuilder tb) {
    if (tb.inTableScope("td"))
        tb.processEndTag("td");
    else
        tb.processEndTag("th"); // only here if th or td in scope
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

private void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    String data = character.getData();
    if (StringUtil.isBlank(data)) {
        tb.insertCharacterNode(character); // keep the token and its source range; no filtering needed
        return;
    }

    tb.error(state);
    String whitespace = data.replaceAll("[^\\t\\n\\f\\r ]", ""); // ignore text, but keep whitespace in the same token
    if (!whitespace.isEmpty()) {
        character.data(whitespace); // reuse the token to keep its source range
        tb.insertCharacterNode(character);
    }
}

private boolean processAsHtml(Token t, HtmlTreeBuilder tb) {
    return tb.state().process(t, tb);
}

private boolean breakoutToHtml(Token t, HtmlTreeBuilder tb) {
    // https://html.spec.whatwg.org/multipage/parsing.html#parsing-main-inforeign
    while (!tb.getStack().isEmpty()) {
        Element current = tb.currentElement();
        if (isHtmlEl(current)
            || HtmlTreeBuilder.isMathmlTextIntegration(current)
            || HtmlTreeBuilder.isHtmlIntegration(current))
            break;
        tb.pop();
    }
    return processAsHtml(t, tb);
}

public boolean process(Token t, HtmlTreeBuilder tb) {
    switch (state) {
        case Initial:
            return initialProcess(t, tb);
        case BeforeHtml:
            return beforeHtmlProcess(t, tb);
        case BeforeHead:
            return beforeHeadProcess(t, tb);
        case InHead:
            return inHeadProcess(t, tb);
        case AfterHead:
            return afterHeadProcess(t, tb);
        case InBody:
            return inBodyProcess(t, tb);
        case Text:
            return textProcess(t, tb);
        case InTable:
            return inTableProcess(t, tb);
        case InTableText:
            return inTableTextProcess(t, tb);
        case InCaption:
            return inCaptionProcess(t, tb);
        case InColumnGroup:
            return inColumnGroupProcess(t, tb);
        case InTableBody:
            return inTableBodyProcess(t, tb);
        case InRow:
            return inRowProcess(t, tb);
        case InCell:
            return inCellProcess(t, tb);
        case InTemplate:
            return inTemplateProcess(t, tb);
        case AfterBody:
            return afterBodyProcess(t, tb);
        case InFrameset:
            return inFramesetProcess(t, tb);
        case AfterFrameset:
            return afterFramesetProcess(t, tb);
        case AfterAfterBody:
            return afterAfterBodyProcess(t, tb);
        case AfterAfterFrameset:
            return afterAfterFramesetProcess(t, tb);
        case ForeignContent:
            return foreignContentProcess(t, tb);
        default:
            Validate.wtf("Unexpected state: " + this);
    }
    return false;
}

private boolean initialProcess(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        return true; // ignore whitespace until we get the first content
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        // todo: parse error check on expected doctypes
        Token.Doctype d = t.asDoctype();
        String name = tb.settings.preserveTagCase() ? d.getName() : asciiLowerCase(d.getName());
        DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
        doctype.setPubSysKey(d.getPubSysKey());
        tb.getDocument().appendChild(doctype);
        tb.onNodeInserted(doctype);
        // todo: quirk state check on more doctype ids, if deemed useful (most are ancient legacy and presumably irrelevant)
        if (d.isForceQuirks() || !doctype.name().equals("html") || equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
            tb.getDocument().quirksMode(Document.QuirksMode.quirks);
        tb.transition(BeforeHtml);
    } else {
        // todo: check not iframe srcdoc
        tb.getDocument().quirksMode(Document.QuirksMode.quirks); // missing doctype
        tb.transition(BeforeHtml