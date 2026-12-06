private boolean processStartTag(String name, HtmlTreeBuilder tb) {
    if (tb.inScope(name)) {
        tb.error(this);
        return false;
    }
    tb.insertElementFor(tb.newStartTag(name));
    return true;
}

private boolean processEndTag(String name, HtmlTreeBuilder tb) {
    if (tb.currentElementIs(name)) {
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
        tb.clearFormattingElementsToLastMarker();
        tb.transition(tb.getTransition());
    } else if (tb.inScope(name)) {
        tb.error(this);
        return false;
    } else if (tb.inTableScope(name)) {
        tb.clearStackToTableContext();
        tb.pop();
        tb.transition(InTableBody);
    } else if (tb.inColumnGroupScope(name)) {
        tb.clearStackToColumnGroupContext();
        tb.pop();
        tb.transition(InTable);
    } else if (tb.inCaptionScope(name)) {
        tb.clearStackToCaptionContext();
        tb.pop();
        tb.transition(InTable);
    } else if (tb.inRowScope(name)) {
        tb.clearStackToRowContext();
        tb.pop();
        tb.transition(InTableBody);
    } else if (tb.inCellScope(name)) {
        tb.clearStackToCellContext();
        tb.pop();
        tb.transition(InRow);
    } else if (tb.inTemplateScope(name)) {
        tb.popTemplateMode();
        tb.pushTemplateMode(InBody);
        tb.transition(InBody);
    } else if (tb.inFramesetScope(name)) {
        tb.clearStackToFramesetContext();
        tb.pop();
        tb.transition(InBody);
    } else {
        tb.error(this);
        return false;
    }
    return true;
}

private boolean processAnyTag(Token t, HtmlTreeBuilder tb) {
    return tb.process(t, InBody);
}

private boolean processForeignContent(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        Token.Character c = t.asCharacter();
        boolean disableFrameset = tb.framesetOk() && !StringUtil.isBlank(c.getData());
        tb.insertCharacterNode(c, true);
        if (disableFrameset) tb.framesetOk(false);
        return true;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag()) {
        Token.StartTag start = t.asStartTag();
        if (isHtmlEl(start)) {
            return processAnyTag(t, tb);
        }
        if (start.normalName.equals("font") && (start.hasAttributeIgnoreCase("color") || start.hasAttributeIgnoreCase("face") || start.hasAttributeIgnoreCase("size"))) {
            return processAnyTag(t, tb);
        }
        tb.insertForeignElementFor(start, tb.currentElNs());
        tb.tokeniser.transition(tb.tagFor(start.tagName.value(), start.normalName, tb.currentElNs(), tb.settings).textState());
        return true;
    } else if (t.isEndTag()) {
        Token.EndTag end = t.asEndTag();
        if (end.normalName.equals("br") || end.normalName.equals("p")) {
            return processAnyTag(t, tb);
        }
        ArrayList<Element> stack = tb.getStack();
        if (stack.isEmpty()) {
            Validate.wtf("Stack unexpectedly empty");
        }
        int i = stack.size() - 1;
        Element el = stack.get(i);
        if (!el.nameIs(end.normalName)) {
            tb.error(this);
            return false;
        }
        while (i != 0) {
            if (el.nameIs(end.normalName)) {
                tb.popStackToCloseAnyNamespace(el.normalName());
                return true;
            }
            i--;
            el = stack.get(i);
            if (isHtmlEl(el)) {
                return processAnyTag(t, tb);
            }
        }
        return true;
    } else if (t.isEOF()) {
        return true;
    } else {
        Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
    }
}

private boolean processAnyOtherToken(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        tb.insertCharacterNode(t.asCharacter());
        return true;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag()) {
        return processStartTag(t.asStartTag().normalName(), tb);
    } else if (t.isEndTag()) {
        return processEndTag(t.asEndTag().normalName(), tb);
    } else if (t.isEOF()) {
        return true;
    } else {
        Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
    }
}

@Override
boolean process(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
        case Comment:
        case Doctype:
            return processAnyOtherToken(t, tb);
        case StartTag:
            return processStartTag(t.asStartTag().normalName(), tb);
        case EndTag:
            return processEndTag(t.asEndTag().normalName(), tb);
        case Foreign:
            return processForeignContent(t, tb);
        default:
            return processAnyOtherToken(t, tb);
    }
}

private boolean processStartTag(String name, HtmlTreeBuilder tb);
private boolean processEndTag(String name, HtmlTreeBuilder tb);
private boolean processAnyTag(Token t, HtmlTreeBuilder tb);
private boolean processForeignContent(Token t, HtmlTreeBuilder tb);
private boolean processAnyOtherToken(Token t, HtmlTreeBuilder tb);