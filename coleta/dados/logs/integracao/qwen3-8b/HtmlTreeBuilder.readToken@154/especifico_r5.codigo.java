@Override
Token readToken() {
    if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
        return handleWhitespaceInInsertionMode();
    }
    return tokeniser.read();
}

private Token handleWhitespaceInInsertionMode() {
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
        default:
            return Token.NONE;
    }
}

@Override
protected boolean process(Token token) {
    if (noscriptState != null && state != HtmlTreeBuilderState.Text) {
        return processNoscriptToken(token);
    }
    return dispatchProcess(token, state);
}

private boolean dispatchProcess(Token token, HtmlTreeBuilderState state) {
    return state.process(token, this);
}