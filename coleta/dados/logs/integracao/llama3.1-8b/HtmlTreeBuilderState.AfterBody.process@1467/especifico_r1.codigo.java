private boolean process(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
            return processCharacter(t, tb);
        case Comment:
            return processComment(t, tb);
        case Doctype:
            return processDoctype(t, tb);
        case StartTag:
            return processStartTag(t, tb);
        case EndTag:
            return processEndTag(t, tb);
        case EOF:
            return processEOF(t, tb);
        default:
            Validate.wtf("Unexpected state: " + t.type);
    }
}

private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
        return true;
    }
    return processAnythingElse(t, tb);
}

private boolean processComment(Token t, HtmlTreeBuilder tb) {
    tb.insertCommentNode(t.asComment());
    return true;
}

private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    final String name = t.asStartTag().normalName();
    switch (name) {
        case "html":
            return processHtml(t, tb);
        case "head":
            return processHead(t, tb);
        case "body":
            return processBody(t, tb);
        case "frameset":
            return processFrameset(t, tb);
        default:
            return processAnythingElse(t, tb);
    }
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    final String name = t.asEndTag().normalName();
    switch (name) {
        case "html":
            return processHtmlEnd(t, tb);
        case "body":
            return processBodyEnd(t, tb);
        case "head":
            return processHeadEnd(t, tb);
        case "frameset":
            return processFramesetEnd(t, tb);
        default:
            return processAnythingElse(t, tb);
    }
}

private boolean processEOF(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return true;
}

private boolean processAnythingElse(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processHtml(Token t, HtmlTreeBuilder tb) {
    if (tb.getStack().size() > 0 && tb.getStack().get(tb.getStack().size() - 1).nameIs("html")) {
        tb.error(this);
        return false;
    }
    return processHtmlBody(t, tb);
}

private boolean processHtmlBody(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InBody);
    return true;
}

private boolean processHead(Token t, HtmlTreeBuilder tb) {
    if (tb.getStack().size() > 0 && tb.getStack().get(tb.getStack().size() - 1).nameIs("head")) {
        tb.error(this);
        return false;
    }
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InHead);
    return true;
}

private boolean processBody(Token t, HtmlTreeBuilder tb) {
    if (tb.getStack().size() > 0 && tb.getStack().get(tb.getStack().size() - 1).nameIs("body")) {
        tb.error(this);
        return false;
    }
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InBody);
    return true;
}

private boolean processFrameset(Token t, HtmlTreeBuilder tb) {
    if (tb.getStack().size() > 0 && tb.getStack().get(tb.getStack().size() - 1).nameIs("frameset")) {
        tb.error(this);
        return false;
    }
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InFrameset);
    return true;
}

private boolean processHtmlEnd(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("html")) {
        tb.error(this);
        return false;
    }
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(AfterAfterBody);
    return true;
}

private boolean processBodyEnd(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("body")) {
        tb.error(this);
        return false;
    }
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(AfterBody);
    return true;
}

private boolean processHeadEnd(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("head")) {
        tb.error(this);
        return false;
    }
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(AfterHead);
    return true;
}

private boolean processFramesetEnd(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("frameset")) {
        tb.error(this);
        return false;
    }
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(AfterFrameset);
    return true;
}

private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
        return true;
    }
    return processAnythingElse(t, tb);
}

private boolean processComment(Token t, HtmlTreeBuilder tb) {
    tb.insertCommentNode(t.asComment());
    return true;
}

private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    final String name = t.asStartTag().normalName();
    if (t.isHtmlEl()) {
        return processHtmlTag(t, tb);
    } else if (HtmlTreeBuilder.isMathmlTextIntegration(t.asStartTag())) {
        return processMathmlTextIntegration(t, tb);
    } else if (HtmlTreeBuilder.isHtmlIntegration(t.asStartTag())) {
        return processHtmlIntegration(t, tb);
    } else {
        return processForeignTag(t, tb);
    }
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    final String name = t.asEndTag().normalName();
    if (t.isHtmlEl()) {
        return processHtmlEndTag(t, tb);
    } else if (HtmlTreeBuilder.isMathmlTextIntegration(t.asEndTag())) {
        return processMathmlTextIntegrationEnd(t, tb);
    } else if (HtmlTreeBuilder.isHtmlIntegration(t.asEndTag())) {
        return processHtmlIntegrationEnd(t, tb);
    } else {
        return processForeignEndTag(t, tb);
    }
}

private boolean processEOF(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return true;
}

private boolean processAnythingElse(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processHtmlTag(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InBody);
    return true;
}

private boolean processMathmlTextIntegration(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(Text);
    tb.tokeniser.transition(TokeniserState.MathmlText);
    return true;
}

private boolean processHtmlIntegration(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(Text);
    tb.tokeniser.transition(TokeniserState.HtmlIntegration);
    return true;
}

private boolean processForeignTag(Token t, HtmlTreeBuilder tb) {
    String namespace = tb.currentElNs();
    tb.insertForeignElementFor(t.asStartTag(), namespace);
    tb.tokeniser.transition(tb.tagFor(t.asStartTag().tagName.value(), t.asStartTag().normalName, namespace, tb.settings).textState());
    return true;
}

private boolean processHtmlEndTag(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InBody);
    return true;
}

private boolean processMathmlTextIntegrationEnd(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InBody);
    return true;
}

private boolean processHtmlIntegrationEnd(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InBody);
    return true;
}

private boolean processForeignEndTag(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asEndTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.transition(InBody);
    return true;
}