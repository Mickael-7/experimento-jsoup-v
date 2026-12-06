@Override
Token readToken() {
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
                return readWhitespaceToken();
        }
    }
    return tokeniser.read();
}

private Token readWhitespaceToken() {
    return tokeniser.readWhitespace();
}

@Override
protected boolean process(Token token) {
    if (noscriptState != null && state != HtmlTreeBuilderState.Text) {
        return processNoscriptToken(token);
    }
    return dispatchProcess(token, this);
}

private boolean dispatchProcess(Token token, HtmlTreeBuilderState state) {
    return state.process(token, this);
}