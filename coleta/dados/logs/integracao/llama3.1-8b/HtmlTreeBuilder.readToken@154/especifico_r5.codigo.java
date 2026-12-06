@Override
Token readToken() {
    // Extrair Função: separar a lógica de tratamento de leading whitespace em uma função própria
    Token leadingWhitespace = readLeadingWhitespace();
    if (leadingWhitespace != null) {
        return leadingWhitespace;
    }

    // Extrair Função: separar a lógica de tratamento de Data characters em uma função própria
    Token dataCharacter = readDataCharacter();
    if (dataCharacter != null) {
        return dataCharacter;
    }

    // Extrair Função: separar a lógica de tratamento de outros tokens em uma função própria
    return readOtherToken();
}

// Extrair Função: separar a lógica de tratamento de leading whitespace em uma função própria
private Token readLeadingWhitespace() {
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

// Extrair Função: separar a lógica de tratamento de Data characters em uma função própria
private Token readDataCharacter() {
    if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
        // Extrair Função: separar a lógica de tratamento de Data characters em uma função própria
        if (state == HtmlTreeBuilderState.Text) {
            return tokeniser.readDataCharacter();
        }
    }
    return null;
}

// Extrair Função: separar a lógica de tratamento de outros tokens em uma função própria
private Token readOtherToken() {
    return tokeniser.read();
}