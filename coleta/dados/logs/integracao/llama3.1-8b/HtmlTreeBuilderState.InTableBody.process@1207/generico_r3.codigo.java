private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.type == Token.TokenType.Character) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.type == Token.TokenType.StartTag) {
        return startTag(t, tb);
    } else if (t.type == Token.TokenType.EndTag) {
        return endTag(t, tb);
    } else if (t.type == Token.TokenType.EOF) {
        tb.error(this);
        tb.transition(tb.originalState());
        return tb.process(t);
    } else if (t.type == Token.TokenType.Doctype) {
        tb.error(this);
        return false;
    } else if (t.type == Token.TokenType.Comment) {
        tb.insertCommentNode(t.asComment());
        return true;
    } else {
        tb.error(this);
        return false;
    }
}

private boolean startTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();

    switch (name) {
        case "html":
            return processHtmlStartTag(t, tb);
        case "body":
            return processBodyStartTag(t, tb);
        case "frameset":
            return processFramesetStartTag(t, tb);
        case "table":
            return processTableStartTag(t, tb);
        case "template":
            return processTemplateStartTag(t, tb);
        default:
            return processOtherStartTag(t, tb);
    }
}

private boolean endTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    String name = endTag.normalName();

    switch (name) {
        case "html":
            return processHtmlEndTag(t, tb);
        case "body":
            return processBodyEndTag(t, tb);
        case "frameset":
            return processFramesetEndTag(t, tb);
        case "table":
            return processTableEndTag(t, tb);
        case "template":
            return processTemplateEndTag(t, tb);
        default:
            return processOtherEndTag(t, tb);
    }
}

private boolean processHtmlStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks) {
        tb.getDocument().quirksMode(Document.QuirksMode.quirks);
    }
    tb.getDocument().appendChild(new DocumentType("html", null, null));
    tb.insertElementFor(t.asStartTag());
    tb.transition(InBody);
    return true;
}

private boolean processBodyStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    tb.transition(InBody);
    return true;
}

private boolean processFramesetStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InFrameset);
    return true;
}

private boolean processTableStartTag(Token t, HtmlTreeBuilder tb) {
    tb.clearStackToTableContext();
    tb.insertElementFor(t.asStartTag());
    tb.transition(InTable);
    return true;
}

private boolean processTemplateStartTag(Token t, HtmlTreeBuilder tb) {
    tb.popTemplateMode();
    tb.pushTemplateMode(InTable);
    tb.transition(InTable);
    return tb.process(t);
}

private boolean processOtherStartTag(Token t, HtmlTreeBuilder tb) {
    if (isHtmlEl(t.asStartTag())) {
        return processHtmlOtherStartTag(t, tb);
    } else {
        tb.insertForeignElementFor(t.asStartTag(), tb.currentElNs());
        tb.tokeniser.transition(tb.tagFor(t.asStartTag().tagName.value(), t.asStartTag().normalName, tb.currentElNs(), tb.settings).textState());
        return true;
    }
}

private boolean processHtmlOtherStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processHtmlEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.isFragmentParsing()) {
        tb.trackNodePosition(tb.getDocument(), false); // track source position of close; html is left on stack, in case of trailers
        tb.transition(AfterAfterBody);
    }
    return true;
}

private boolean processBodyEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("body")) {
        tb.error(this);
        return false;
    } else {
        tb.clearStackToTableBodyContext();
        tb.pop();
        tb.transition(InTable);
    }
    return true;
}

private boolean processFramesetEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.currentElementIs("frameset")) {
        tb.error(this);
        return false;
    } else {
        tb.pop();
        tb.transition(InBody);
    }
    return true;
}

private boolean processTableEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("table")) {
        tb.error(this);
        return false;
    } else {
        tb.clearStackToTableBodyContext();
        tb.pop();
        tb.transition(InBody);
    }
    return true;
}

private boolean processTemplateEndTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processOtherEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope(t.asEndTag().normalName)) {
        tb.error(this);
        return false;
    } else {
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(t.asEndTag().normalName))
            tb.error(this);
        tb.popStackToClose(t.asEndTag().normalName);
    }
    return true;
}