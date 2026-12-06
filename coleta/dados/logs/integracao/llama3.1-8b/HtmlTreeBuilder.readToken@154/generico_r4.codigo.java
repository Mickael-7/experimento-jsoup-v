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
                return readLeadingWhitespace();
        }
    }
    return readTokenImpl();
}

private Token readTokenImpl() {
    Token token = tokeniser.read();
    if (token.isCharacter()) {
        Token.Character characterToken = token.asCharacter();
        if (characterToken.isCData()) {
            insertCDataNode(characterToken);
        } else {
            insertCharacterNode(characterToken);
        }
    }
    return token;
}

private Token readLeadingWhitespace() {
    return tokeniser.readWhitespace();
}

private void insertCDataNode(Token.Character characterToken) {
    Node node = createCDataNode(characterToken);
    insertNode(node, currentElOrDoc());
    onNodeInserted(node);
}

private Node createCDataNode(Token.Character characterToken) {
    return new CDataNode(characterToken.getData());
}

private void insertCharacterNode(Token.Character characterToken) {
    if (characterToken.getData().isEmpty()) return;
    Element target = currentElOrDoc();
    Node node = createCharacterNode(characterToken, insertionTarget(target));
    insertNode(node, target);
    onNodeInserted(node);
}

private Node createCharacterNode(Token.Character characterToken, Element target) {
    final String data = characterToken.getData();

    if (characterToken.isCData())
        return new CDataNode(data);
    else
        return new TextNode(data);
}