@Override
Token readToken() {
    if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
        return handleWhitespaceTokens();
    }
    return tokeniser.read();
}

private Token handleWhitespaceTokens() {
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
    return tokeniser.read();
}