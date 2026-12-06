// Extrair Função: Divide o método read em métodos menores
private void readData(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(this);
            r.advance();
            t.emit(r.consume());
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            String data = r.consumeData();
            t.emit(data);
            break;
    }
}

private void readDataWhitespace(Tokeniser t, CharacterReader r) {
    char c = r.current();
    if (StringUtil.isWhitespace(c)) {
        t.emit(r.consumeWhitespace());
    } else if (c == '&' && t.isWhitespaceReference()) {
        // whitespace references eg &#32; will extend this run; others will unread until after the whitespace token
        r.advance();
        int[] ref = t.consumeCharacterReference(null, false, false);
        assert ref != null;
        t.emit(ref);
    } else {
        t.transition(Data);
        // splitting before a null could leave a stray space before a later frameset
        if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
    }
}

// Decompor Condicional: Divide o método read em métodos menores
private void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda: Verifique se o método read pode ser simplificado
private void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    char c = r.current();
    if (c == '<')
        t.advanceTransition(advance);
    else if (c == nullChar)
        t.error(current);
    else if (c == eof)
        t.emit(new Token.EOF());
    else {
        String data = r.consumeRawData();
        t.emit(data);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();
        // ...
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    if (r.matchesAsciiAlpha()) {
        // ...
    } else {
        // ...
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readProcessingInstructionTarget(Tokeniser t, CharacterReader r) {
    char c = r.current();
    if (isProcessingInstructionWhitespace(t, c) || c == '?' || c == '>') {
        // ...
    } else if (r.matchesAsciiAlpha() || r.matches('_')) {
        // ...
    } else {
        // ...
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readCommentStart(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '-':
            t.transition(CommentStartDash);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append(replacementChar);
            t.transition(Comment);
            break;
        case '>':
            t.error(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            r.unconsume();
            t.transition(Comment);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readCommentStartDash(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '-':
            r.advance();
            t.transition(CommentEnd);
            break;
        case '>':
            t.error(this);
            r.advance();
            t.emitCommentPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append('-');
            t.transition(Comment);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readComment(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '-':
            t.advanceTransition(CommentEndDash);
            break;
        case nullChar:
            t.error(this);
            r.advance();
            t.commentPending.append(replacementChar);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append(r.consumeToAny('-', nullChar));
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readCommentEndDash(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '-':
            t.transition(CommentEnd);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append('-').append(replacementChar);
            t.transition(Comment);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append('-').append(c);
            t.transition(Comment);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readCommentEnd(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '>':
            t.emitCommentPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append("--").append(replacementChar);
            t.transition(Comment);
            break;
        case '!':
            t.transition(CommentEndBang);
            break;
        case '-':
            t.commentPending.append('-');
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append("--").append(c);
            t.transition(Comment);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readCommentEndBang(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '-':
            t.commentPending.append("--!");
            t.transition(CommentEndDash);
            break;
        case '>':
            t.emitCommentPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.commentPending.append("--!").append(replacementChar);
            t.transition(Comment);
            break;
        case eof:
            t.eofError(this);
            t.emitCommentPending();
            t.transition(Data);
            break;
        default:
            t.commentPending.append("--!").append(c);
            t.transition(Comment);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readDoctypePublicIdentifier_doubleQuoted(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '"':
            t.transition(AfterDoctypePublicIdentifier);
            break;
        case nullChar:
            t.error(this);
            t.doctypePending.publicIdentifier.append(replacementChar);
            break;
        case '>':
            t.error(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        default:
            t.doctypePending.publicIdentifier.append(c);
    }
}

// Extrair Função: Divide o método read em métodos menores
private void readDoctypePublicIdentifier_singleQuoted(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '\'':
            t.transition(AfterDoctypePublicIdentifier);
            break;
        case nullChar:
            t.error(this);
            t.doctypePending.publicIdentifier.append(replacementChar);
            break;
        case '>':
            t.error(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctypePending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.doctypePending.forceQuirks = true;
            t.emitDoctype