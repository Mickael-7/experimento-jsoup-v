private static boolean processToken(Token t, HtmlTreeBuilder tb) {
    return processToken(t.type, t, tb);
}

private static boolean processToken(TokenType type, Token t, HtmlTreeBuilder tb) {
    switch (type) {
        case Character:
            return processCharacterToken(t, tb);
        case Comment:
            return processCommentToken(t, tb);
        case Doctype:
            return processDoctypeToken(t, tb);
        case StartTag:
            return processStartTagToken(t, tb);
        case EndTag:
            return processEndTagToken(t, tb);
        case EOF:
            return processEoftoken(t, tb);
        default:
            Validate.wtf("Unexpected token type: " + type);
    }
}

private boolean processCharacterToken(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
        return true;
    } else {
        tb.error(this);
        tb.processWithFosterInserts(t);
        return true;
    }
}

private boolean processCommentToken(Token t, HtmlTreeBuilder tb) {
    tb.insertCommentNode(t.asComment());
    return true;
}

private boolean processDoctypeToken(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processStartTagToken(Token t, HtmlTreeBuilder tb) {
    return processStartTag(t.asStartTag(), tb);
}

private boolean processEndTagToken(Token t, HtmlTreeBuilder tb) {
    return processEndTag(t.asEndTag(), tb);
}

private boolean processEoftoken(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.pop();
    tb.transition(tb.originalState());
    return tb.process(t);
}

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    String name = startTag.normalName();
    if (isHtmlEl(startTag)) {
        return processHtmlStartTag(startTag, tb);
    } else if (isSpecial(startTag)) {
        return processSpecialStartTag(startTag, tb);
    } else if (name.equals("html")) {
        return processHtmlStartTag(startTag, tb);
    } else if (name.equals("body")) {
        return processBodyStartTag(startTag, tb);
    } else if (name.equals("frameset")) {
        return processFramesetStartTag(startTag, tb);
    } else if (name.equals("template")) {
        return processTemplateStartTag(startTag, tb);
    } else {
        return processOtherStartTag(startTag, tb);
    }
}

private boolean processHtmlStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.processStartTag("html");
    return tb.process(startTag);
}

private boolean processSpecialStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processBodyStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.processStartTag("body");
    return tb.process(startTag);
}

private boolean processFramesetStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.insertElementFor(startTag);
    return true;
}

private boolean processTemplateStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.pushTemplateMode();
    tb.transition(InTemplate);
    return tb.process(startTag);
}

private boolean processOtherStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    String name = startTag.normalName();
    if (isForeignEl(startTag)) {
        return processForeignStartTag(startTag, tb);
    } else {
        return processHtmlStartTag(startTag, tb);
    }
}

private boolean processForeignStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    String namespace = tb.currentElNs();
    tb.insertForeignElementFor(startTag, namespace);
    return true;
}

private boolean processEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    String name = endTag.normalName();
    if (name.equals("template")) {
        return processTemplateEndTag(endTag, tb);
    } else if (name.equals("frameset")) {
        return processFramesetEndTag(endTag, tb);
    } else {
        return processHtmlEndTag(endTag, tb);
    }
}

private boolean processTemplateEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.pop();
    tb.transition(InHead);
    return true;
}

private boolean processFramesetEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.pop();
    tb.transition(InBody);
    return true;
}

private boolean processHtmlEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    String name = endTag.normalName();
    if (name.equals("html")) {
        return processHtmlEndTag(endTag, tb);
    } else {
        tb.error(this);
        return false;
    }
}

private boolean processHtmlEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("html")) {
        tb.error(this);
        return false;
    } else {
        tb.popStackToClose("html");
        tb.clearFormattingElementsToLastMarker();
        tb.transition(InBody);
        return true;
    }
}