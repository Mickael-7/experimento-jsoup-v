private boolean process(Token t, HtmlTreeBuilder tb) {
    switch (this) {
        case Initial:
            return processInitial(t, tb);
        case BeforeHtml:
            return processBeforeHtml(t, tb);
        case BeforeHead:
            return processBeforeHead(t, tb);
        case InHead:
            return processInHead(t, tb);
        case AfterHead:
            return processAfterHead(t, tb);
        case InBody:
            return processInBody(t, tb);
        case Text:
            return processText(t, tb);
        case InTable:
            return processInTable(t, tb);
        case InTableText:
            return processInTableText(t, tb);
        case InCaption:
            return processInCaption(t, tb);
        case InColumnGroup:
            return processInColumnGroup(t, tb);
        case InTableBody:
            return processInTableBody(t, tb);
        case InRow:
            return processInRow(t, tb);
        case InCell:
            return processInCell(t, tb);
        case InTemplate:
            return processInTemplate(t, tb);
        case AfterBody:
            return processAfterBody(t, tb);
        case InFrameset:
            return processInFrameset(t, tb);
        case AfterFrameset:
            return processAfterFrameset(t, tb);
        case AfterAfterBody:
            return processAfterAfterBody(t, tb);
        case AfterAfterFrameset:
            return processAfterAfterFrameset(t, tb);
        case ForeignContent:
            return processForeignContent(t, tb);
        default:
            Validate.wtf("Unexpected state: " + this);
    }
}

private boolean processInitial(Token t, HtmlTreeBuilder tb) {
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

private boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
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

private boolean processBeforeHead(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        return InBody.process(t, tb); // does not transition
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
        Element head = tb.insertElementFor(t.asStartTag());
        tb.setHeadElement(head);
        tb.transition(InHead);
    } else if (t.isEndTag() && (inSorted(t.asEndTag().normalName(), BeforeHtmlToHead))) {
        tb.processStartTag("head");
        return tb.process(t);
    } else if (t.isEndTag()) {
        tb.error(this);
        return false;
    } else {
        tb.processStartTag("head");
        return tb.process(t);
    }
    return true;
}

private boolean processInHead(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
    }
    final String name;
    switch (t.type) {
        case Comment:
            tb.insertCommentNode(t.asComment());
            break;
        case Doctype:
            tb.error(this);
            return false;
        case StartTag:
            Token.StartTag start = t.asStartTag();
            name = start.normalName();
            if (name.equals("html")) {
                return InBody.process(t, tb);
            } else if (inSorted(name, InHeadEmpty)) {
                Element el = tb.insertEmptyElementFor(start);
                // jsoup special: update base the first time it is seen
                if (name.equals("base") && el.hasAttr("href"))
                    tb.maybeSetBaseUri(el);
            } else if (name.equals("meta")) {
                tb.insertEmptyElementFor(start);
            } else if (name.equals("title")) {
                HandleTextState(start, tb, tb.tagFor(start).textState());
            } else if (inSorted(name, InHeadRaw)) {
                HandleTextState(start, tb, tb.tagFor(start).textState());
            } else if (name.equals("noscript")) {
                tb.startNoscript(start);
            } else if (name.equals("script")) {
                // skips some script rules as won't execute them
                HandleTextState(start, tb, TokeniserState.ScriptData);
            } else if (name.equals("head")) {
                tb.error(this);
                return false;
            } else if (name.equals("template")) {
                tb.insertElementFor(start);
                tb.insertMarkerToFormattingElements();
                tb.framesetOk(false);
                tb.transition(InTemplate);
                tb.pushTemplateMode(InTemplate);
            } else {
                return anythingElse(t, tb);
            }
            break;
        case EndTag:
            Token.EndTag end = t.asEndTag();
            name = end.normalName();
            if (name.equals("head")) {
                tb.pop();
                tb.transition(AfterHead);
            } else if (inSorted(name, Constants.InHeadEnd)) {
                return anythingElse(t, tb);
            } else if (name.equals("template")) {
                if (!tb.onStack(name)) {
                    tb.error(this);
                } else {
                    tb.generateImpliedEndTags(true);
                    if (!tb.currentElementIs(name)) tb.error(this);
                    tb.popStackToClose(name);
                    tb.clearFormattingElementsToLastMarker();
                    tb.popTemplateMode();
                    tb.resetInsertionMode();
                }
            }
            else {
                tb.error(this);
                return false;
            }
            break;
        default:
            return anythingElse(t, tb);
    }
    return true;
}

private boolean processAfterHead(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
    } else if (t.isStartTag()) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        if (name.equals("html")) {
            return tb.process(t, InBody);
        } else if (name.equals("body")) {
            tb.insertElementFor(startTag);
            tb.framesetOk(false);
            tb.transition(InBody);
        } else if (name.equals("frameset")) {
            tb.insertElementFor(startTag);
            tb.transition(InFrameset);
        } else if (inSorted(name, InBodyStartToHead)) {
            tb.error(this);
            Element head = tb.getHeadElement();
            tb.push(head);
            tb.process(t, InHead);
            tb.removeFromStack(head);
        } else if (name.equals("head")) {
            tb.error(this);
            return false;
        } else {
            anythingElse(t, tb);
        }
    } else if (t.isEndTag()) {
        String name = t.asEndTag().normalName();
        if (inSorted(name, AfterHeadBody)) {
            anythingElse(t, tb);
        } else if (name.equals("template")) {
            tb.process(t, InHead);
        }
        else {
            tb.error(this);
            return false;
        }
    } else {
        anythingElse(t, tb);
    }
    return true;
}

private boolean processInBody(Token t, HtmlTreeBuilder tb)