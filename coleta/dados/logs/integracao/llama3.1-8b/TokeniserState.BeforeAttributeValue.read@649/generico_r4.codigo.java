// Novo método que lê um caractere na sequência de dados
private static void readDataChar(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.current();
    switch (c) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(current);
            r.advance();
            t.emit(replacementChar);
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            t.emit(r.consume());
            break;
    }
}

// Novo método que lê uma sequência de dados
private static void readDataSequence(Tokeniser t, CharacterReader r, TokeniserState current) {
    String data = r.consumeData();
    t.emit(data);
}

// Novo método que lê um caractere de referência de caractere em uma sequência de dados
private static void readCharRefInData(Tokeniser t, CharacterReader r) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
}

// Novo método que lê uma sequência de dados em whitespace
private static void readWhitespaceDataSequence(Tokeniser t, CharacterReader r) {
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

// Novo método que lê um caractere em uma tag de fechamento
private static void readEndTagChar(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.current();
    if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
        r.advance();
        t.transition(BeforeAttributeName);
    } else if (c == '/') {
        r.advance();
        t.transition(SelfClosingStartTag);
    } else if (c == '>') {
        r.advance();
        t.emitTagPending();
        t.transition(Data);
    } else if (c == nullChar) {
        t.error(current);
        r.advance();
    } else if (c == eof) {
        t.eofError(current);
        t.emitTagPending();
        t.transition(Data);
    } else {
        t.tagPending.appendTagName(c);
        t.transition(TagName);
    }
}

// Novo método que lê uma sequência de dados em tag de fechamento
private static void readEndTagSequence(Tokeniser t, CharacterReader r, TokeniserState current) {
    String name = r.consumeLetterSequence();
    t.tagPending.appendTagName(name);
}

// Novo método que lê uma sequência de dados em atributo
private static void readAttributeSequence(Tokeniser t, CharacterReader r, TokeniserState current) {
    String value = r.consumeAttributeQuoted(false);
    if (value.length() > 0)
        t.tagPending.appendAttributeValue(value, r.pos() - 1, r.pos());
    else
        t.tagPending.setEmptyAttributeValue();
}

// Novo método que lê uma sequência de dados em atributo com duplo aspas
private static void readDoubleQuotedAttributeSequence(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '"':
            t.transition(AfterAttributeValue_quoted);
            break;
        case '&':
            int[] ref = t.consumeCharacterReference('"', true, false);
            if (ref != null)
                t.tagPending.appendAttributeValue(ref, r.pos() - 1, r.pos());
            else
                t.tagPending.appendAttributeValue('&', r.pos() - 1, r.pos());
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos() - 1, r.pos());
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        default:
            r.unconsume();
            t.error(this);
            t.transition(BeforeAttributeName);
    }
}

// Novo método que lê uma sequência de dados em atributo com aspas simples
private static void readSingleQuotedAttributeSequence(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '\'':
            t.transition(AfterAttributeValue_quoted);
            break;
        case '&':
            int[] ref = t.consumeCharacterReference('\'', true, false);
            if (ref != null)
                t.tagPending.appendAttributeValue(ref, r.pos() - 1, r.pos());
            else
                t.tagPending.appendAttributeValue('&', r.pos() - 1, r.pos());
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos() - 1, r.pos());
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        default:
            r.unconsume();
            t.error(this);
            t.transition(BeforeAttributeName);
    }
}

// Novo método que lê uma sequência de dados em atributo sem aspas
private static void readUnquotedAttributeSequence(Tokeniser t, CharacterReader r) {
    String value = r.consumeToAnySorted(attributeValueUnquoted);
    if (value.length() > 0)
        t.tagPending.appendAttributeValue(value, r.pos() - 1, r.pos());

    char c = r.current();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            t.transition(BeforeAttributeName);
            break;
        case '&':
            int[] ref = t.consumeCharacterReference('>', true, false);
            if (ref != null)
                t.tagPending.appendAttributeValue(ref, r.pos() - 1, r.pos());
            else
                t.tagPending.appendAttributeValue('&', r.pos() - 1, r.pos());
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos() - 1, r.pos());
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '<':
        case '=':
        case '`':
            t.error(this);
            t.tagPending.appendAttributeValue(c, r.pos() - 1, r.pos());
            break;
        default:
            t.tagPending.appendAttributeValue(c, r.pos() - 1, r.pos());
    }
}

// Novo método que lê uma sequência de dados em atributo com duplo aspas após um caractere de referência de caractere
private static void readDoubleQuotedAttributeSequenceAfterCharRef(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '"':
            t.transition(AfterAttributeValue_quoted);
            break;
        case '&':
            int[] ref = t.consumeCharacterReference('"', true, false);
            if (ref != null)
                t.tagPending.appendAttributeValue(ref, r.pos() - 1, r.pos());
            else
                t.tagPending.appendAttributeValue('&', r.pos() - 1, r.pos());
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos() - 1, r.pos());
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        default:
            r.unconsume();
            t.error(this);
            t.transition(BeforeAttributeName);
    }
}

// Novo método que lê uma sequência de dados em atributo com aspas simples após um caractere de referência de caractere
private static void readSingleQuotedAttributeSequenceAfterCharRef(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '\'':
            t.transition(AfterAttributeValue_quoted);
            break;
        case '&':
            int[] ref = t.consumeCharacterReference('\'', true, false);
            if (ref != null)
                t.tagPending.appendAttributeValue(ref, r.pos() - 1, r.pos());
            else
                t.tagPending.appendAttributeValue('&', r.pos() - 1, r.pos());
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos() - 1, r.pos());
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        default:
            r.unconsume();
            t.error(this);
            t.transition(BeforeAttributeName);
    }
}

// Novo método que lê uma sequência de dados em atributo sem aspas após um caractere de referência de caractere
private static void readUnquotedAttributeSequenceAfterCharRef(Tokeniser t, CharacterReader r) {
    char c = r.current();