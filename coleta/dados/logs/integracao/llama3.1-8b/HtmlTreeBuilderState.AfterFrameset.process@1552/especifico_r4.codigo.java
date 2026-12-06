// Mover todos os casos para métodos separados
private boolean processWhitespace(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
        return true;
    }
    return false;
}

private boolean processComment(Token t, HtmlTreeBuilder tb) {
    if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    }
    return false;
}

private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
    if (t.isDoctype()) {
        tb.error(this);
        return false;
    }
    return false;
}

// Extrair o método processStartTag para processar start tags
private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();
    switch (name) {
        case "html":
            return processHtmlStartTag(t, tb);
        case "body":
            return processBodyStartTag(t, tb);
        case "frameset":
            return processFramesetStartTag(t, tb);
        case "template":
            return processTemplateStartTag(t, tb);
        default:
            return processOtherStartTag(t, tb);
    }
}

// Extrair o método processEndTag para processar end tags
private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    String name = endTag.normalName();
    switch (name) {
        case "table":
            return processTableEndTag(t, tb);
        case "body":
            return processBodyEndTag(t, tb);
        case "html":
            return processHtmlEndTag(t, tb);
        case "form":
            return processFormEndTag(t, tb);
        case "p":
            return processPEndTag(t, tb);
        case "dd":
        case "dt":
            return processDdDtEndTag(t, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processHeadingEndTag(t, tb);
        default:
            return processOtherEndTag(t, tb);
    }
}

// Extrair o método processHtmlStartTag para processar start tags de 'html'
private boolean processHtmlStartTag(Token t, HtmlTreeBuilder tb) {
    tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
    tb.onNodeInserted(tb.getDocument());
    tb.getDocument().quirksMode(Document.QuirksMode.quirks);
    tb.transition(BeforeHtml);
    return true;
}

// Extrair o método processBodyStartTag para processar start tags de 'body'
private boolean processBodyStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    tb.transition(InBody);
    return true;
}

// Extrair o método processFramesetStartTag para processar start tags de 'frameset'
private boolean processFramesetStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InFrameset);
    return true;
}

// Extrair o método processTemplateStartTag para processar start tags de 'template'
private boolean processTemplateStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    tb.transition(InTemplate);
    tb.pushTemplateMode(InTemplate);
    return true;
}

// Extrair o método processOtherStartTag para processar start tags de outros nomes
private boolean processOtherStartTag(Token t, HtmlTreeBuilder tb) {
    return anythingElse(t, tb);
}

// Extrair o método processTableEndTag para processar end tags de 'table'
private boolean processTableEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("table")) {
        tb.error(this);
        return false;
    } else {
        tb.popStackToClose("table");
        tb.resetInsertionMode();
    }
    return true;
}

// Extrair o método processBodyEndTag para processar end tags de 'body'
private boolean processBodyEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.inTableScope("body")) {
        tb.error(this);
        return false;
    } else {
        if (tb.onStackNot(InBodyEndOtherErrors))
            tb.error(this);
        tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
        tb.transition(AfterBody);
    }
    return true;
}

// Extrair o método processHtmlEndTag para processar end tags de 'html'
private boolean processHtmlEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.onStack("body")) {
        tb.error(this);
        return false; // ignore
    } else {
        if (tb.onStackNot(InBodyEndOtherErrors))
            tb.error(this);
        tb.transition(AfterBody);
        return tb.process(t); // re-process
    }
}

// Extrair o método processFormEndTag para processar end tags de 'form'
private boolean processFormEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.isParsingTemplateContents()) {
        Element currentForm = tb.getFormElement();
        tb.setFormElement(null);
        if (currentForm == null || !tb.inScope(name)) {
            tb.error(this);
            return false;
        }
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(name))
            tb.error(this);
        // remove currentForm from stack. will shift anything under up.
        tb.removeFromStack(currentForm);
    } else { // template on stack
        if (!tb.inScope(name)) {
            tb.error(this);
            return false;
        }
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(name)) tb.error(this);
        tb.popStackToClose(name);
    }
    return true;
}

// Extrair o método processPEndTag para processar end tags de 'p'
private boolean processPEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.inButtonScope(name)) {
        tb.error(this);
        tb.processStartTag(name); // if no p to close, creates an empty <p></p>
        return tb.process(endTag);
    } else {
        tb.generateImpliedEndTags(name);
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
    }
    return true;
}

// Extrair o método processDdDtEndTag para processar end tags de 'dd' e 'dt'
private boolean processDdDtEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.inScope(name)) {
        tb.error(this);
        return false;
    } else {
        tb.generateImpliedEndTags(name);
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
    }
    return true;
}

// Extrair o método processHeadingEndTag para processar end tags de 'h1', 'h2', 'h3', 'h4', 'h5' e 'h6'
private boolean processHeadingEndTag(Token t, HtmlTreeBuilder tb) {
    if (!tb.hasHeadingInScope()) {
        tb.error(this);
        return false;
    } else {
        tb.generateImpliedEndTags(name);
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(Constants.Headings);
    }
    return true;
}

// Extrair o método processOtherEndTag para processar end tags de outros nomes
private boolean processOtherEndTag(Token t, HtmlTreeBuilder tb) {
    return anythingElse(t, tb);
}

// Extrair o método anythingElse para processar outros tokens
private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    return false;
}

// Extrair o método processToken para processar tokens
@Override
boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isDoctype()) {
        return processDoctype(t, tb);
    } else if (t.isWhitespace()) {
        return processWhitespace(t, tb);
    } else if (t.isComment()) {
        return processComment(t, tb);
    } else if (t.isStartTag()) {
        return processStartTag(t, tb);
    } else if (t.isEndTag()) {
        return processEndTag(t, tb);
    } else if (t.isEOF()) {
        if (tb.templateModeSize() > 0)
            return tb.process(t, InTemplate);
        if (tb.onStackNot(InBodyEndOtherErrors))
            tb.error(this);
        // stop parsing
        return true;
    } else {
        return false;
    }
}