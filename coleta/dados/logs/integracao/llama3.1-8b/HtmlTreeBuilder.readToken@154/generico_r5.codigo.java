@Override
Token readToken() {
    // the spec processes Data characters individually; return leading whitespace first
    // so that the current insertion mode handles it, before following text takes another route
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
            default:
                // handle Data characters individually
                return readDataCharacters();
        }
    } else {
        return tokeniser.read();
    }
}

private Token readDataCharacters() {
    StringBuilder data = new StringBuilder();
    while (tokeniser.charPending() != null && tokeniser.charPending().isData()) {
        data.append(tokeniser.charPending().getData());
        tokeniser.consumeCharacter();
    }
    return new Token.Character(data.toString());
}