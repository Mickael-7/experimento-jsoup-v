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
                return tokeniser.readWhitespace();
        }
    }
    return readTokenFromStream();
}

private Token readTokenFromStream() {
    Token token = tokeniser.read();
    if (token == null) {
        error("Unexpected EOF");
    }
    return token;
}