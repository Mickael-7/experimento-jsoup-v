private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        if (!tb.isParsingTemplateContents()) {
            Token.Doctype d = t.asDoctype();
            String name = tb.settings.preserveTagCase() ? d.getName() : asciiLowerCase(d.getName());
            DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
            doctype.setPubSysKey(d.getPubSysKey());
            tb.getDocument().appendChild(doctype);
            tb.onNodeInserted(doctype);
            if (d.isForceQuirks() || !doctype.name().equals("html") || equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
                tb.getDocument().quirksMode(Document.QuirksMode.quirks);
            tb.transition(BeforeHtml);
        } else {
            tb.error(this);
            return false;
        }
    } else if (t.isStartTag()) {
        return processStartTag(t, tb);
    } else if (t.isEndTag()) {
        return processEndTag(t, tb);
    } else if (t.isCharacter()) {
        return processCharacter(t, tb);
    } else if (t.isEOF()) {
        return processEof(t, tb);
    } else {
        tb.error(this);
        return false;
    }
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag start = t.asStartTag();
    String name = start.normalName();

    switch (name) {
        case "html":
            tb.insertElementFor(start);
            tb.transition(BeforeHtml);
            break;
        case "body":
            tb.insertElementFor(start);
            tb.transition(InBody);
            break;
        case "frameset":
            tb.insertElementFor(start);
            tb.transition(InFrameset);
            break;
        case "head":
            tb.insertElementFor(start);
            tb.setHeadElement(tb.currentElement());
            tb.transition(InHead);
            break;
        case "template":
            tb.insertElementFor(start);
            tb.pushTemplateMode(InTemplate);
            tb.transition(InTemplate);
            break;
        default:
            return processOtherStartTag(t, tb);
    }
    return true;
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag end = t.asEndTag();
    String name = end.normalName();

    switch (name) {
        case "html":
            tb.pop();
            tb.transition(AfterBody);
            break;
        case "body":
            tb.pop();
            tb.transition(AfterBody);
            break;
        case "frameset":
            tb.pop();
            tb.transition(AfterFrameset);
            break;
        case "head":
            tb.pop();
            tb.transition(AfterHead);
            break;
        case "template":
            tb.pop();
            tb.popTemplateMode();
            tb.transition(InHead);
            break;
        default:
            return processOtherEndTag(t, tb);
    }
    return true;
}

private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
    Token.Character c = t.asCharacter();
    c.normalizeNulls(false);
    if (!c.getData().isEmpty()) {
        tb.reconstructFormattingElements();
        tb.insertCharacterNode(c);
    }
    return true;
}

private boolean processEof(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    if (tb.onStackNot(InBodyEndOtherErrors))
        tb.error(this);
    // stop parsing
    return true;
}

private boolean processOtherStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag start = t.asStartTag();
    String name = start.normalName();
    if (isHtmlEl(start)) {
        tb.insertElementFor(start);
        return true;
    } else {
        tb.error(this);
        return false;
    }
}

private boolean processOtherEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag end = t.asEndTag();
    String name = end.normalName();
    if (isHtmlEl(end)) {
        tb.pop();
        return true;
    } else {
        tb.error(this);
        return false;
    }
}