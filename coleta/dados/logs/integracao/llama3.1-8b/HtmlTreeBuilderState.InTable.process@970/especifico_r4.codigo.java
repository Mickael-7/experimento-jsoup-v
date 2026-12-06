// Método que processa um token e um árvore de construção de HTML
private boolean processToken(Token token, HtmlTreeBuilderState state) {
    if (token.isWhitespace()) {
        return true; // Ignora espaços em branco até encontrar o conteúdo
    } else if (token.isComment()) {
        tb.insertCommentNode(token.asComment());
    } else if (token.isDoctype()) {
        tb.error(this);
        return false;
    } else if (token.isStartTag()) {
        return processStartTag(token, tb);
    } else if (token.isEndTag()) {
        return processEndTag(token, tb);
    } else if (token.isCharacter()) {
        tb.insertCharacterNode(token.asCharacter());
    } else if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de início de tag
private boolean processStartTag(Token token, HtmlTreeBuilder tb) {
    Token.StartTag startTag = token.asStartTag();
    String name = startTag.normalName();
    if (name.equals("html")) {
        tb.insertElementFor(startTag);
        return tb.processToken(token);
    } else if (inSorted(name, BeforeHtmlToHead)) {
        tb.error(this);
        tb.processStartTag("html");
        return tb.processToken(token);
    } else if (name.equals("head")) {
        Element head = tb.insertElementFor(startTag);
        tb.setHeadElement(head);
        tb.transition(InHead);
        return true;
    } else if (inSorted(name, InHeadEmpty)) {
        Element el = tb.insertEmptyElementFor(startTag);
        // jsoup special: update base the first time it is seen
        if (name.equals("base") && el.hasAttr("href"))
            tb.maybeSetBaseUri(el);
    } else if (name.equals("title")) {
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    } else if (inSorted(name, InHeadRaw)) {
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    } else if (name.equals("noscript")) {
        tb.startNoscript(startTag);
    } else if (name.equals("script")) {
        // skips some script rules as won't execute them
        HandleTextState(startTag, tb, TokeniserState.ScriptData);
    } else if (name.equals("template")) {
        tb.insertElementFor(startTag);
        tb.insertMarkerToFormattingElements();
        tb.framesetOk(false);
        tb.transition(InTemplate);
        tb.pushTemplateMode(InTemplate);
    } else {
        return anythingElse(token, tb);
    }
    return true;
}

// Método que processa um token de fim de tag
private boolean processEndTag(Token token, HtmlTreeBuilder tb) {
    Token.EndTag endTag = token.asEndTag();
    String name = endTag.normalName();
    if (name.equals("head")) {
        tb.pop();
        tb.transition(AfterHead);
    } else if (inSorted(name, InHeadEnd)) {
        tb.processStartTag("head");
        return tb.processToken(token);
    } else if (name.equals("template")) {
        if (!tb.onStack(name)) {
            tb.error(this);
        } else {
            tb.generateImpliedEndTags(true);
            if (!tb.currentElementIs(name)) tb.error(this);
            tb.popStackToClose(name);
            tb.clearFormattingElementsToLastMarker();
            tb.popTemplateMode();
            tb.resetInsertionMode();
        }
    } else {
        tb.error(this);
        return false;
    }
    return true;
}

// Método que processa qualquer outro token
private boolean anythingElse(Token token, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.processWithFosterInserts(token);
    return true;
}

// Método que processa um token de caractere
private boolean processCharacterToken(Token token, HtmlTreeBuilder tb) {
    if (token.isCharacter()) {
        Token.Character c = token.asCharacter();
        c.normalizeNulls(false);
        if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
    } else {
        // insert gathered table text into the correct element:
        if (tb.getPendingTableCharacters().size() > 0) {
            final Token og = tb.currentToken; // update current token, so we can track cursor pos correctly
            for (Token.Character c : tb.getPendingTableCharacters()) {
                tb.currentToken = c;
                if (!isWhitespace(c)) {
                    // InTable anything else section:
                    tb.error(this);
                    tb.processWithFosterInserts(c);
                } else
                    tb.insertCharacterNode(c);
            }
            tb.currentToken = og;
            tb.resetPendingTableCharacters();
        }
        tb.transition(tb.originalState());
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de comentário
private boolean processCommentToken(Token token, HtmlTreeBuilder tb) {
    if (token.isComment()) {
        tb.insertCommentNode(token.asComment());
    }
    return true;
}

// Método que processa um token de tipo doctype
private boolean processDoctypeToken(Token token, HtmlTreeBuilder tb) {
    if (token.isDoctype()) {
        tb.error(this);
        return false;
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa um token de EOF
private boolean processEoftoken(Token token, HtmlTreeBuilder tb) {
    if (token.isEOF()) {
        return tb.processToken(token);
    }
    return true;
}

// Método que processa