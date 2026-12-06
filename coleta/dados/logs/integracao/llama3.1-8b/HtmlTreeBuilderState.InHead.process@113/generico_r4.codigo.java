private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    }

    switch (tb.state()) {
        case Initial:
            return initialProcess(t, tb);
        case BeforeHtml:
            return beforeHtmlProcess(t, tb);
        case InHead:
            return inHeadProcess(t, tb);
        case AfterHtml:
            return afterHtmlProcess(t, tb);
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
            throw new UnsupportedOperationException("Unsupported state: " + tb.state());
    }
}

private boolean initialProcess(Token t, HtmlTreeBuilder tb) {
    if (t.isWhitespace()) {
        return true;
    } else if (t.isDoctype()) {
        tb.getDocument().appendChild(t.asDoctype());
        tb.onNodeInserted(t.asDoctype());
        if (t.asDoctype().isForceQuirks() || !t.asDoctype().getName().equals("html") || equalsIgnoreAsciiCase(t.asDoctype().getPublicId(), "HTML")) {
            tb.getDocument().quirksMode(Document.QuirksMode.quirks);
        }
        tb.transition(BeforeHtml);
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        tb.getDocument().appendChild(t.asStartTag());
        tb.onNodeInserted(t.asStartTag());
        tb.transition(BeforeHtml);
    } else {
        tb.getDocument().quirksMode(Document.QuirksMode.quirks);
        tb.transition(BeforeHtml);
        return tb.process(t); // re-process token
    }
    return true;
}

private boolean beforeHtmlProcess(Token t, HtmlTreeBuilder tb) {
    if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isStartTag()) {
        if (t.asStartTag().normalName().equals("html")) {
            tb.error(this);
            return false;
        } else {
            tb.processStartTag("html");
            tb.transition(BeforeHtml);
        }
    } else {
        tb.error(this);
        return false;
    }
    return true;
}

private boolean inHeadProcess(Token t, HtmlTreeBuilder tb) {
    if (t.isWhitespace()) {
        tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag()) {
        Token.StartTag startTag = t.asStartTag();
        if (startTag.normalName().equals("html")) {
            return InBody.process(t, tb); // does not transition
        } else if (startTag.normalName().equals("head")) {
            Element head = tb.insertElementFor(t.asStartTag());
            tb.setHeadElement(head);
            tb.transition(InHead);
        } else {
            tb.processStartTag("head");
            return tb.process(t);
        }
    } else if (t.isEndTag()) {
        if (t.asEndTag().normalName().equals("head")) {
            tb.pop();
            tb.transition(AfterHtml);
        } else {
            tb.error(this);
            return false;
        }
    } else {
        tb.error(this);
        return false;
    }
    return true;
}

// ... (rest of the methods remain the same)