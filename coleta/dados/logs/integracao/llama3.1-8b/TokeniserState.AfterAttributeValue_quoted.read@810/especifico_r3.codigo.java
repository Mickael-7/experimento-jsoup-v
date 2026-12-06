private static void readData(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(this);
            r.advance();
            t.emit(replacementChar);
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            String data = r.consumeData();
            t.emit(data);
    }
}

private static void readDataWhitespace(Tokeniser t, CharacterReader r) {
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

// ... (outras implementações de métodos)

private static void readCharacterReferenceInData(Tokeniser t, CharacterReader r) {
    readCharRef(t, Data);
}

private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
}

private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    switch (r.current()) {
        case '<':
            t.advanceTransition(advance);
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
            String data = r.consumeRawData();
            t.emit(data);
            break;
    }
}

// ... (outras implementações de métodos)