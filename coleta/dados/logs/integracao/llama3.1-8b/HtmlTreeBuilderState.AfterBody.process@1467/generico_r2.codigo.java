private boolean process(Token t, HtmlTreeBuilder tb) {
    return processImpl(t, tb, this);
}

private boolean processImpl(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    if (t == null || tb == null) {
        throw new NullPointerException("Token and HtmlTreeBuilder must not be null");
    }

    switch (t.type) {
        case Character:
            processCharacterToken(t, tb);
            break;
        case Comment:
            processCommentToken(t, tb);
            break;
        case Doctype:
            processDoctypeToken(t, tb);
            break;
        case EOF:
            processEoftToken(t, tb);
            break;
        case StartTag:
            processStartTagToken(t, tb, state);
            break;
        case EndTag:
            processEndTagToken(t, tb, state);
            break;
        default:
            throw new UnexpectedStateException("Unexpected token type: " + t.type);
    }

    return true;
}

private void processCharacterToken(Token t, HtmlTreeBuilder tb) {
    if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), InTableFoster)) {
        tb.resetPendingTableCharacters();
        tb.markInsertionMode();
        tb.transition(InTableText);
        return;
    }

    if (t.isCharacter()) {
        Token.Character c = t.asCharacter();
        c.normalizeNulls(false);
        if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
    }

    tb.transition(tb.originalState());
}

private void processCommentToken(Token t, HtmlTreeBuilder tb) {
    if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
    }
}

private void processDoctypeToken(Token t, HtmlTreeBuilder tb) {
    if (t.isDoctype()) {
        tb.error(this);
        return;
    }
}

private void processEoftToken(Token t, HtmlTreeBuilder tb) {
    if (t.isEOF()) {
        tb.pop();
        tb.transition(tb.originalState());
    }
}

private void processStartTagToken(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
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
            return processUnknownStartTag(t, tb, state);
    }
}

private void processHtmlStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InBody);
}

private void processBodyStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InBody);
}

private void processFramesetStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InFrameset);
}

private void processTemplateStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InTemplate);
}

private void processUnknownStartTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    if (inSorted(t.asStartTag().normalName(), Constants.InHeadEmpty)) {
        tb.insertEmptyElementFor(t.asStartTag());
    } else if (inSorted(t.asStartTag().normalName(), Constants.InHeadRaw)) {
        HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    } else {
        tb.error(state);
        tb.insertElementFor(t.asStartTag());
    }
}

private void processEndTagToken(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    Token.EndTag endTag = t.asEndTag();
    String name = endTag.normalName();

    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        case "html":
            tb.error(this);
            if (!tb.onStack("body")) {
                tb.error(this);
                return;
            } else {
                tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
                tb.transition(AfterBody);
            }
            break;
        default:
            tb.error(state);
            tb.popStackToClose(name);
    }
}

private void processEoftToken(Token t, HtmlTreeBuilder tb) {
    if (t.isEOF()) {
        tb.error(this);
    }
}

private boolean inSorted(String name, String[] array) {
    for (String s : array) {
        if (s.equals(name)) {
            return true;
        }
    }
    return false;
}

private static class UnexpectedStateException extends RuntimeException {
    public UnexpectedStateException(String message) {
        super(message);
    }
}