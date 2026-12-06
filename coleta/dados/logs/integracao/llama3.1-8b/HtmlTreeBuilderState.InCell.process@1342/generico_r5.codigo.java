private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t == null) {
        throw new NullPointerException("Token cannot be null");
    }

    if (t.isWhitespace()) {
        insertWhitespace(t, tb);
        return true;
    } else if (t.isComment()) {
        insertComment(t, tb);
        return true;
    } else if (t.isDoctype()) {
        processDoctype(t, tb);
        return true;
    } else if (t.isStartTag()) {
        processStartTag(t, tb);
        return true;
    } else if (t.isEndTag()) {
        processEndTag(t, tb);
        return true;
    } else if (t.isEOF()) {
        processEOF(t, tb);
        return true;
    } else {
        throw new UnsupportedOperationException("Unsupported token type: " + t.type);
    }
}

private void insertWhitespace(Token t, HtmlTreeBuilder tb) {
    if (tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.insertCharacterNode(t.asCharacter());
    } else {
        tb.insertCharacterNode(t.asCharacter(), true);
    }
}

private void insertComment(Token t, HtmlTreeBuilder tb) {
    tb.insertCommentNode(t.asComment());
}

private void processDoctype(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
}

private void processStartTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asStartTag().normalName();
    if (isHtmlEl(t.asStartTag())) {
        processHtmlStartTag(t, tb);
    } else if (isForeignContent(t.asStartTag())) {
        processForeignStartTag(t, tb);
    } else {
        tb.error(this);
    }
}

private void processHtmlStartTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asStartTag().normalName();
    if (name.equals("html")) {
        tb.insertElementFor(t.asStartTag());
    } else {
        tb.error(this);
    }
}

private void processForeignStartTag(Token t, HtmlTreeBuilder tb) {
    String namespace = tb.currentElNs();
    tb.insertForeignElementFor(t.asStartTag(), namespace);
    TokeniserState textState = tb.tagFor(t.asStartTag().tagName(), t.asStartTag().normalName, namespace, tb.settings).textState();
    if (textState != null) {
        tb.tokeniser.transition(textState);
    }
}

private void processEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName();
    if (isHtmlEl(t.asEndTag())) {
        processHtmlEndTag(t, tb);
    } else {
        tb.error(this);
    }
}

private void processHtmlEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName();
    if (name.equals("html")) {
        tb.clearStackToHtmlContext();
    } else {
        tb.error(this);
    }
}

private void processEOF(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
}

private void insertCharacterNode(Token.Character character, boolean isForeign) {
    if (isForeign) {
        tb.insertCharacterNode(character, true);
    } else {
        tb.insertCharacterNode(character);
    }
}

private boolean isInActiveFormattingElements(Element element) {
    return tb.isActiveFormattingElement(element);
}

private boolean isForeignContent(Token.StartTag startTag) {
    return tb.isInForeignContent();
}