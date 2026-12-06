private Token readToken() {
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

    // Extrair Função: movei a logica de leitura de tokens para uma função separada.
    return tokeniser.read();
}

private boolean useCurrentOrForeignInsert(Token token) {
    // Extrair Função: movei a logica de uso de currentOrForeignInsert para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    return useCurrentInsert(token) || useForeignInsert(token);
}

private boolean useCurrentInsert(Token token) {
    // Extrair Função: movei a logica de uso de currentInsert para uma função separada.
    return stack.isEmpty() || isHtmlElementAdjustedCurrentElement();
}

private boolean isHtmlElementAdjustedCurrentElement() {
    // Extrair Função: movei a logica de verificação de elemento HTML para uma função separada.
    return NamespaceHtml.equals(adjustedCurrentElement().tag().namespace());
}

private boolean useForeignInsert(Token token) {
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    return isMathmlTextIntegration(adjustedCurrentElement()) && !isTokenMathmlTextIntegrationToken(token);
}

private boolean isMathmlTextIntegration(Element el) {
    // Extrair Função: movei a logica de verificação de elemento MathML para uma função separada.
    return Parser.NamespaceMathml.equals(el.tag().namespace()) && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration);
}

private boolean isTokenMathmlTextIntegrationToken(Token token) {
    // Extrair Função: movei a logica de verificação de token MathML para uma função separada.
    if (token.isStartTag()) {
        String name = token.asStartTag().normalName();
        return name.equals("mglyph") || name.equals("malignmark");
    } else if (token.isCharacter()) {
        return true;
    } else {
        return false;
    }
}

private boolean useForeignInsert(Token token) {
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    return isHtmlIntegration(adjustedCurrentElement()) && (token.isStartTag() || token.isCharacter());
}

private boolean isHtmlIntegration(Element el) {
    // Extrair Função: movei a logica de verificação de elemento HTML para uma função separada.
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}

private Token readWhitespace() {
    // Extrair Função: movei a logica de leitura de tokens para uma função separada.
    return tokeniser.readWhitespace();
}

private Token read() {
    // Extrair Função: movei a logica de leitura de tokens para uma função separada.
    return tokeniser.read();
}

private boolean process(Token token) {
    if (noscriptState != null && state != HtmlTreeBuilderState.Text)
        return processNoscriptToken(token);
    HtmlTreeBuilderState dispatch = useCurrentOrForeignInsert(token) ? this.state : ForeignContent;
    return dispatch.process(token, this);
}

private boolean processNoscriptToken(Token token) {
    // Extrair Função: movei a logica de processamento de tokens noscript para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    if (token.isEOF()) {
        endNoscript();
        return process(token);
    } else if (token.isDoctype()) {
        error(state);
        return false;
    } else if (token.isStartTag()) {
        return insertNoscriptStartTag(token.asStartTag());
    } else if (token.isEndTag()) {
        return closeNoscriptEndTag(token.asEndTag());
    } else if (token.isComment()) {
        return insertNoscriptComment(token.asComment());
    } else if (token.isCharacter()) {
        return insertNoscriptCharacter(token.asCharacter());
    } else {
        return false;
    }
}

private boolean insertNoscriptStartTag(Token.StartTag start) {
    // Extrair Função: movei a logica de inserção de token start noscript para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    if (start.isSelfClosing()) {
        // Extrair Função: movei a logica de tratamento de token self-closing para uma função separada.
        return insertNoscriptSelfClosing(start);
    } else {
        // Extrair Função: movei a logica de inserção de token start noscript para uma função separada.
        return insertNoscriptNormal(start);
    }
}

private boolean insertNoscriptSelfClosing(Token.StartTag start) {
    // Extrair Função: movei a logica de tratamento de token self-closing para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    if (currentElement() == start) {
        pop();
    } else {
        // Extrair Função: movei a logica de inserção de token start noscript para uma função separada.
        return insertNoscriptNormal(start);
    }
}

private boolean insertNoscriptNormal(Token.StartTag start) {
    // Extrair Função: movei a logica de inserção de token start noscript para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    if (start.isSelfClosing()) {
        // Extrair Função: movei a logica de tratamento de token self-closing para uma função separada.
        return insertNoscriptSelfClosing(start);
    } else {
        // Extrair Função: movei a logica de inserção de token start noscript para uma função separada.
        return insertNoscriptNotSelfClosing(start);
    }
}

private boolean insertNoscriptNotSelfClosing(Token.StartTag start) {
    // Extrair Função: movei a logica de inserção de token start noscript para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    // Substituir Condicional Aninhada por Cláusulas de Guarda: removi a condição aninhada e transformei em uma série de cláusulas de guarda.
    if (tokeniser.transition(TokeniserState.ScriptData)) {
        markInsertionMode();
        transition(HtmlTreeBuilderState.Text);
    }
    framesetOk(false);
    return true;
}

private boolean insertNoscriptSelfClosing(Token.StartTag start) {
    // Extrair Função: movei a logica de tratamento de token self-closing para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    if (currentElement() == start) {
        pop();
    } else {
        // Extrair Função: movei a logica de inserção de token start noscript para uma função separada.
        return insertNoscriptNormal(start);
    }
}

private boolean insertNoscriptComment(Token.Comment comment) {
    // Extrair Função: movei a logica de inserção de token comment noscript para uma função separada.
    return insertCommentNode(comment);
}

private boolean insertNoscriptCharacter(Token.Character character) {
    // Extrair Função: movei a logica de inserção de token character noscript para uma função separada.
    return insertCharacterNode(character);
}

private boolean processNoscriptToken(Token token) {
    // Extrair Função: movei a logica de processamento de tokens noscript para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    if (token.isEOF()) {
        endNoscript();
        return process(token);
    } else if (token.isDoctype()) {
        error(state);
        return false;
    } else if (token.isStartTag()) {
        return processNoscriptStartToken(token);
    } else if (token.isEndTag()) {
        return processNoscriptEndToken(token);
    } else if (token.isComment()) {
        return processNoscriptCommentToken(token);
    } else if (token.isCharacter()) {
        return processNoscriptCharacterToken(token);
    } else {
        return false;
    }
}

private boolean processNoscriptStartToken(Token token) {
    // Extrair Função: movei a logica de processamento de token start noscript para uma função separada.
    // Decompor Condicional: removi a condição complexa e transformei em uma série de condições mais simples.
    if (token.isSelfClosing()) {
        // Extrair Função: movei a logica de tratamento