private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isWhitespace()) {
        return processWhitespace(t, tb);
    } else if (t.isComment()) {
        return processComment(t, tb);
    } else if (t.isDoctype()) {
        return processDoctype(t, tb);
    } else if (t.isStartTag()) {
        return processStartTag(t, tb);
    } else if (t.isEndTag()) {
        return processEndTag(t, tb);
    } else if (t.isEOF()) {
        return processEOF(t, tb);
    } else {
        return processCharacter(t, tb);
    }
}

private boolean processWhitespace(Token t, HtmlTreeBuilder tb) {
    if (tb.isInBody() && tb.framesetOk()) {
        tb.insertCharacterNode(t.asCharacter());
        tb.framesetOk(false);
    } else {
        tb.insertCharacterNode(t.asCharacter());
    }
    return true;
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
    switch (tb.state()) {
        case Initial:
            return processStartTagInitial(t, tb);
        case BeforeHtml:
            return processStartTagBeforeHtml(t, tb);
        case BeforeHead:
            return processStartTagBeforeHead(t, tb);
        case InHead:
            return processStartTagInHead(t, tb);
        case AfterHead:
            return processStartTagAfterHead(t, tb);
        case InBody:
            return processStartTagInBody(t, tb);
        case InTable:
            return processStartTagInTable(t, tb);
        case InCaption:
            return processStartTagInCaption(t, tb);
        case InColumnGroup:
            return processStartTagInColumnGroup(t, tb);
        case InTableBody:
            return processStartTagInTableBody(t, tb);
        case InRow:
            return processStartTagInRow(t, tb);
        case InCell:
            return processStartTagInCell(t, tb);
        case InTemplate:
            return processStartTagInTemplate(t, tb);
        case InFrameset:
            return processStartTagInFrameset(t, tb);
        case AfterFrameset:
            return processStartTagAfterFrameset(t, tb);
        case ForeignContent:
            return processStartTagForeignContent(t, tb);
        default:
            Validate.wtf("Unexpected state: " + tb.state());
            return false;
    }
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    switch (tb.state()) {
        case Initial:
            return processEndTagInitial(t, tb);
        case BeforeHtml:
            return processEndTagBeforeHtml(t, tb);
        case BeforeHead:
            return processEndTagBeforeHead(t, tb);
        case InHead:
            return processEndTagInHead(t, tb);
        case AfterHead:
            return processEndTagAfterHead(t, tb);
        case InBody:
            return processEndTagInBody(t, tb);
        case InTable:
            return processEndTagInTable(t, tb);
        case InCaption:
            return processEndTagInCaption(t, tb);
        case InColumnGroup:
            return processEndTagInColumnGroup(t, tb);
        case InTableBody:
            return processEndTagInTableBody(t, tb);
        case InRow:
            return processEndTagInRow(t, tb);
        case InCell:
            return processEndTagInCell(t, tb);
        case InTemplate:
            return processEndTagInTemplate(t, tb);
        case InFrameset:
            return processEndTagInFrameset(t, tb);
        case AfterFrameset:
            return processEndTagAfterFrameset(t, tb);
        case ForeignContent:
            return processEndTagForeignContent(t, tb);
        default:
            Validate.wtf("Unexpected state: " + tb.state());
            return false;
    }
}

private boolean processEOF(Token t, HtmlTreeBuilder tb) {
    if (tb.state() == Text) {
        tb.pop();
        tb.transition(tb.originalState());
        return tb.process(t);
    } else if (tb.state() == InTemplate) {
        while (tb.onStack("template")) {
            tb.error(this);
            tb.popStackToClose("template");
            tb.clearFormattingElementsToLastMarker();
            tb.popTemplateMode();
            tb.resetInsertionMode();
        }
        return tb.process(t);
    } else {
        return true;
    }
}

private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
    if (tb.state() == InTableText) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (tb.state() == InFrameset) {
        processFramesetCharacters(t.asCharacter(), tb, this);
    } else {
        tb.insertCharacterNode(t.asCharacter());
    }
    return true;
}

private boolean processStartTagInitial(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        return true;
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(BeforeHtml);
    } else {
        tb.error(this);
        tb.transition(BeforeHtml);
        return tb.process(t);
    }
    return true;
}

private boolean processStartTagBeforeHtml(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(BeforeHead);
    } else {
        tb.error(this);
        tb.transition(BeforeHead);
        return tb.process(t);
    }
    return true;
}

private boolean processStartTagBeforeHead(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        return tb.process(t, InBody);
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
        tb.insertElementFor(t.asStartTag());
        tb.setHeadElement(tb.insertElementFor(t.asStartTag()));
        tb.transition(InHead);
    } else {
        tb.error(this);
        tb.transition(InHead);
        return tb.process(t);
    }
    return true;
}

private boolean processStartTagInHead(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        return InBody.process(t, tb);
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
        tb.error(this);
        return false;
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("template")) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(InHead);
    } else {
        tb.error(this);
        tb.transition(InHead);
        return tb.process(t);
    }
    return true;
}

private boolean processStartTagAfterHead(Token t, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    } else if (t.isDoctype()) {
        tb.error(this);
        return false;
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
        return tb.process(t, InBody);
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("body")) {
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
        tb.transition(InBody);
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("frameset")) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(InFrameset);
    } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
        tb.error(this);
        return false;
    } else {
        tb.error(this);
        tb.transition(InBody);
        return tb.process(t);
    }
    return true;
}

private boolean processStartTagInBody(Token t, HtmlTreeBuilder tb) {
    // ... (metodos similares para os outros estados)
}

private