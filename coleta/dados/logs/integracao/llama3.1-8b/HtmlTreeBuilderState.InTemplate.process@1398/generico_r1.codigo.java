private void process(Token t, HtmlTreeBuilder tb) {
    switch (tb.state()) {
        case Initial:
            return initial(t, tb);
        case BeforeHtml:
            return beforeHtml(t, tb);
        case BeforeHead:
            return beforeHead(t, tb);
        case InHead:
            return inHead(t, tb);
        case AfterHead:
            return afterHead(t, tb);
        case InBody:
            return inBody(t, tb);
        case Text:
            return text(t, tb);
        case InTable:
            return inTable(t, tb);
        case InTableText:
            return inTableText(t, tb);
        case InCaption:
            return inCaption(t, tb);
        case InColumnGroup:
            return inColumnGroup(t, tb);
        case InTableBody:
            return inTableBody(t, tb);
        case InRow:
            return inRow(t, tb);
        case InCell:
            return inCell(t, tb);
        case InTemplate:
            return inTemplate(t, tb);
        case AfterBody:
            return afterBody(t, tb);
        case InFrameset:
            return inFrameset(t, tb);
        case AfterFrameset:
            return afterFrameset(t, tb);
        case AfterAfterBody:
            return afterAfterBody(t, tb);
        case AfterAfterFrameset:
            return afterAfterFrameset(t, tb);
        case ForeignContent:
            return foreignContent(t, tb);
        default:
            throw new AssertionError("Unexpected state: " + tb.state());
    }
}

private boolean initial(Token t, HtmlTreeBuilder tb) {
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
        tb.transition(BeforeHtml);
        return tb.process(t); // re-process token
    }
    return true;
}

private boolean beforeHtml(Token t, HtmlTreeBuilder tb) {
    if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(BeforeHead);
    } else if (t.isEndTag() && (inSorted(t.asEndTag().normalName(), BeforeHtmlToHead))) {
        return anythingElse(t, tb);
    } else if (t.isEndTag()) {
        tb.error(this);
        return false;
    } else {
        return anythingElse(t, tb);
    }
    return true;
}

// ... (rest of the code remains the same)