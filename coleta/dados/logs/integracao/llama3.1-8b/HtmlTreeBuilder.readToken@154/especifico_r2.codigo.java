private Token readTokenLeadingWhitespace() {
    if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
        switch (state) {
            case Initial:
            case BeforeHtml:
            case BeforeHead:
            case InHead:
            case AfterHead:
            case InColumnGroup:
            case AfterBody:
            case AfterAfterBody:
            case AfterAfterFrameset:
                return tokeniser.readWhitespace();
        }
    }
    return null;
}

private Token readTokenCharacter() {
    if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
        return tokeniser.read();
    }
    return null;
}

@Override
Token readToken() {
    Token leadingWhitespace = readTokenLeadingWhitespace();
    if (leadingWhitespace != null) {
        return leadingWhitespace;
    }
    return readTokenCharacter();
}

private boolean useCurrentOrForeignInsertForLeadingWhitespace() {
    // https://html.spec.whatwg.org/multipage/parsing.html#tree-construction
    // If the stack of open elements is empty
    if (stack.isEmpty())
        return true;
    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns))
        return true;

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (tokeniser.charPending().isStartTag()
                && !"mglyph".equals(tokeniser.charPending().asStartTag().normalName)
                && !"malignmark".equals(tokeniser.charPending().asStartTag().normalName))
                return true;
        if (tokeniser.charPending().isCharacter())
                return true;
    }
    // If the adjusted current node is a MathML annotation-xml element and the token is a start tag whose tag name is "svg"
    if (Parser.NamespaceMathml.equals(ns)
        && el.nameIs("annotation-xml")
        && tokeniser.charPending().isStartTag()
        && "svg".equals(tokeniser.charPending().asStartTag().normalName))
        return true;

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el)
        && (tokeniser.charPending().isStartTag() || tokeniser.charPending().isCharacter()))
        return true;

    // If the token is an end-of-file token
    return tokeniser.charPending().isEOF();
}

private boolean useCurrentOrForeignInsertForCharacter() {
    return useCurrentOrForeignInsert(tokeniser.charPending());
}

private boolean useCurrentOrForeignInsert(Token token) {
    return useCurrentOrForeignInsertForLeadingWhitespace() || useCurrentOrForeignInsertForCharacter();
}