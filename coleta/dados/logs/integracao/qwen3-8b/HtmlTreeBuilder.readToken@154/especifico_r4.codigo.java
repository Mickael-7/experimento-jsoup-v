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
            return tokeniser.readWhitespace();
    }
}