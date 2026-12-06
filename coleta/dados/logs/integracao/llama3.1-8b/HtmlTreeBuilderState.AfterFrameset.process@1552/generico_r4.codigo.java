private boolean process(Token t, HtmlTreeBuilder tb) {
    return processWithFosterInserts(t, tb);
}

private boolean processWithFosterInserts(Token t, HtmlTreeBuilder tb) {
    switch (tb.state()) {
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
            Validate.wtf("Unexpected state: " + tb.state());
            return false;
    }
}

private boolean processInitial(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        return true;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        Token.Doctype d = t.asDoctype();
        // ...
    } else {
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
            // ...
        case EndTag:
            Token.EndTag end = t.asEndTag();
            name = end.normalName();
            // ...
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
        // ...
    } else if (t.isEndTag()) {
        String name = t.asEndTag().normalName();
        // ...
    } else {
        anythingElse(t, tb);
    }
    return true;
}

private boolean processInBody(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character: {
            Token.Character c = t.asCharacter();
            c.normalizeNulls(false);
            if (c.getData().isEmpty()) break;
            tb.reconstructFormattingElements();
            tb.insertCharacterNode(c);
            break;
        }
        case Comment: {
            tb.insertCommentNode(t.asComment());
            break;
        }
        case Doctype: {
            tb.error(this);
            return false;
        }
        case StartTag:
            return inBodyStartTag(t, tb);
        case EndTag:
            return inBodyEndTag(t, tb);
        case EOF:
            if (tb.templateModeSize() > 0)
                return tb.process(t, InTemplate);
            if (tb.onStackNot(InBodyEndOtherErrors))
                tb.error(this);
            // stop parsing
            break;
        default:
            Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
    }
    return true;
}

private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    // ...
}

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();
    // ...
}

private boolean processText(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isEOF()) {
        tb.error(this);
        // if current node is script: already started
        tb.pop();
        tb.transition(tb.originalState());
        if (tb.state() == Text) // stack is such that we couldn't transition out; just close
            tb.transition(InBody);
        return tb.process(t);
    } else if (t.isEndTag()) {
        // if: An end tag whose tag name is "script" -- scripting nesting level, if evaluating scripts
        tb.pop();
        tb.transition(tb.originalState());
    }
    return true;
}

private boolean processInTable(Token t, HtmlTreeBuilder tb) {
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
    } else {
        anythingElse(t, tb);
    }
    return true;
}

private boolean processInTableText(Token t, HtmlTreeBuilder tb) {
    if (t.type == Token.TokenType.Character) {
        Token.Character c = t.asCharacter();
        c.normalizeNulls(false);
        if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
    } else {
        // insert gathered table text into the correct element:
        if (tb.getPendingTableCharacters().size() > 0) {
            final Token og = tb.currentToken; // update current token, so we can track cursor pos correctly
            for (Token.Character c : tb.getPendingTableCharacters()) {