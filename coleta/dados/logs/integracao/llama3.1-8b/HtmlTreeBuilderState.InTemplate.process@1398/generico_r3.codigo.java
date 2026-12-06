private void process(Token t, HtmlTreeBuilder tb) {
    if (t.isError()) {
        tb.error(this);
        return false;
    }

    switch (tb.state()) {
        case Initial:
            return initialProcess(t, tb);
        case BeforeHtml:
            return beforeHtmlProcess(t, tb);
        case AfterHtml:
            return afterHtmlProcess(t, tb);
        case InHead:
            return inHeadProcess(t, tb);
        case BeforeHead:
            return beforeHeadProcess(t, tb);
        case InBody:
            return inBodyProcess(t, tb);
        case InFrameset:
            return inFramesetProcess(t, tb);
        case AfterFrameset:
            return afterFramesetProcess(t, tb);
        case AfterBody:
            return afterBodyProcess(t, tb);
        case AfterAfterBody:
            return afterAfterBodyProcess(t, tb);
        case AfterAfterFrameset:
            return afterAfterFramesetProcess(t, tb);
        case Text:
            return textProcess(t, tb);
        case InTable:
            return inTableProcess(t, tb);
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
        case ForeignContent:
            return foreignContentProcess(t, tb);
        default:
            Validate.wtf("Unexpected state: " + tb.state());
    }
}

// ...

private boolean initialProcess(Token t, HtmlTreeBuilder tb) {
    if (t.isWhitespace()) {
        return true;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        return doctypeProcess(t, tb);
    } else {
        return processStartTag("html", t, tb);
    }
}

private boolean beforeHtmlProcess(Token t, HtmlTreeBuilder tb) {
    if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isWhitespace()) {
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
}

// ...

private boolean inBodyProcess(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
            return characterProcess(t, tb);
        case Comment:
            return commentProcess(t, tb);
        case Doctype:
            return doctypeProcess(t, tb);
        case StartTag:
            return startTagProcess(t, tb);
        case EndTag:
            return endTagProcess(t, tb);
        case EOF:
            return eofProcess(t, tb);
        default:
            Validate.wtf("Unexpected state: " + t.type);
    }
}

// ...

private boolean characterProcess(Token t, HtmlTreeBuilder tb) {
    Token.Character character = t.asCharacter();
    character.normalizeNulls(false);
    if (!character.getData().isEmpty()) {
        tb.reconstructFormattingElements();
        tb.insertCharacterNode(character);
    }
    return true;
}

private boolean startTagProcess(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();
    // ...
}

private boolean endTagProcess(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    String name = endTag.normalName();
    // ...
}

// ...

private boolean inTableProcess(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter() && tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), InTableFoster)) {
        tb.resetPendingTableCharacters();
        tb.markInsertionMode();
        tb.transition(InTableText);
        return tb.process(t);
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag()) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        // ...
    } else if (t.isEndTag()) {
        Token.EndTag endTag = t.asEndTag();
        String name = endTag.normalName();
        // ...
    } else if (t.isEOF()) {
        return tb.process(t, InBody);
    }
    return anythingElse(t, tb);
}

// ...

private boolean inTemplateProcess(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
        case Comment:
        case Doctype:
            tb.process(t, InBody);
            break;
        case StartTag:
            String name = t.asStartTag().normalName();
            if (inSorted(name, InTemplateToHead))
                tb.process(t, InHead);
            else if (inSorted(name, InTemplateToTable)) {
                tb.popTemplateMode();
                tb.pushTemplateMode(InTable);
                tb.transition(InTable);
                return tb.process(t);
            } else {
                tb.popTemplateMode();
                tb.pushTemplateMode(InBody);
                tb.transition(InBody);
                return tb.process(t);
            }
            break;
        case EndTag:
            name = t.asEndTag().normalName();
            if (name.equals("template"))
                tb.process(t, InHead);
            else {
                tb.error(this);
                return false;
            }
            break;
        case EOF:
            if (!tb.onStack("template")) {
                return true;
            }
            while (tb.onStack("template")) {
                tb.error(this);
                tb.popStackToClose("template");
                tb.clearFormattingElementsToLastMarker();
                tb.popTemplateMode();
                tb.resetInsertionMode();
            }
            return tb.process(t);
        default:
            Validate.wtf("Unexpected state: " + t.type);
    }
    return true;
}

// ...