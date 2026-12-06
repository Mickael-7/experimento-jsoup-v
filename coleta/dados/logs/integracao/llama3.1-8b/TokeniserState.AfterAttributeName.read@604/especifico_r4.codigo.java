// Extrair Função
private static void readData(Tokeniser t, CharacterReader r) {
    if (r.current() == '&') {
        t.advanceTransition(CharacterReferenceInData);
    } else if (r.current() == '<') {
        t.advanceTransition(TagOpen);
    } else if (r.current() == nullChar) {
        t.error(this);
        t.emit(r.consume());
    } else if (r.current() == eof) {
        t.emit(new Token.EOF());
    } else {
        String data = r.consumeData();
        t.emit(data);
    }
}

// Extrair Função
private static void readDataWhitespace(Tokeniser t, CharacterReader r) {
    if (StringUtil.isWhitespace(r.current())) {
        t.emit(r.consumeWhitespace());
    } else if (r.current() == '&' && t.isWhitespaceReference()) {
        r.advance();
        int[] ref = t.consumeCharacterReference(null, false, false);
        if (ref != null)
            t.emit(ref);
        else
            t.emit('&');
    } else {
        t.transition(Data);
        if (r.current() != nullChar && t.charPending.data.hasData())
            t.emitCharacters();
    }
}

// Decompor Condicional
private static void readCharacterReferenceInData(Tokeniser t, CharacterReader r) {
    readCharRef(t, Data);
}

// Decompor Condicional
private static void readCharacterReferenceInRcdata(Tokeniser t, CharacterReader r) {
    readCharRef(t, Rcdata);
}

// Decompor Condicional
private static void readTagOpen(Tokeniser t, CharacterReader r) {
    if (r.current() == '!') {
        t.advanceTransition(MarkupDeclarationOpen);
    } else if (r.current() == '/') {
        t.advanceTransition(EndTagOpen);
    } else if (r.current() == '?') {
        t.advanceTransition(ProcessingInstructionOpen);
    } else {
        if (r.matchesAsciiAlpha()) {
            t.createTagPending(true);
            t.transition(TagName);
        } else {
            t.error(this);
            t.emit('<');
            t.transition(Data);
        }
    }
}

// Decompor Condicional
private static void readEndTagOpen(Tokeniser t, CharacterReader r) {
    if (r.isEmpty()) {
        t.eofError(this);
        t.emit("</");
        t.transition(Data);
    } else if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(TagName);
    } else if (r.matches('>')) {
        t.error(this);
        t.advanceTransition(Data);
    } else {
        t.error(this);
        t.createBogusCommentPending();
        t.transition(BogusComment);
    }
}

// Decompor Condicional
private static void readTagName(Tokeniser t, CharacterReader r) {
    // previous TagOpen state did NOT consume, will have a letter char in current
    String tagName = r.consumeTagName();
    t.tagPending.appendTagName(tagName);

    char c = r.consume();
    if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
        t.transition(BeforeAttributeName);
    } else if (c == '/') {
        t.transition(SelfClosingStartTag);
    } else if (c == '>') {
        t.emitTagPending();
        t.transition(Data);
    } else if (c == nullChar) {
        t.tagPending.appendTagName(replacementStr);
    } else if (c == eof) {
        t.eofError(this);
        t.transition(Data);
    } else {
        t.tagPending.appendTagName(c);
    }
}

// Decompor Condicional
private static void readCharacterReference(Tokeniser t, CharacterReader r, TokeniserState state) {
    readCharRef(t, state);
}

// Decompor Condicional
private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState state) {
    if (r.current() == '<') {
        t.advanceTransition(RawtextLessthanSign);
    } else if (r.current() == nullChar) {
        t.error(state);
        r.advance();
        t.emit(replacementChar);
    } else if (r.current() == eof) {
        t.emit(new Token.EOF());
    } else {
        String data = r.consumeRawData();
        t.emit(data);
    }
}

// Decompor Condicional
private static void readCharRef(Tokeniser t, TokeniserState state) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(state);
}

// Decompor Condicional
private static void readRawtextLessthanSign(Tokeniser t, CharacterReader r) {
    if (r.matches('/')) {
        t.advanceTransition(RawtextEndTagOpen);
    } else {
        t.emit('<');
        t.transition(Rawtext);
    }
}

// Decompor Condicional
private static void readRawtextEndTagOpen(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, RawtextEndTagName, Rawtext);
}

// Decompor Condicional
private static void readRawtextEndTagName(Tokeniser t, CharacterReader r) {
    handleDataEndTag(t, r, Rawtext);
}

// Decompor Condicional
private static void readScriptDataLessthanSign(Tokeniser t, CharacterReader r) {
    if (r.matches('/')) {
        r.advance();
        t.transition(ScriptDataEndTagOpen);
    } else if (r.matches('!')) {
        r.advance();
        t.emit("<!");
        t.transition(ScriptDataEscapeStart);
    } else {
        t.emit('<');
        t.transition(ScriptData);
    }
}

// Decompor Condicional
private static void readScriptDataEndTagOpen(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEndTagName, ScriptData);
}

// Decompor Condicional
private static void readScriptDataEndTagName(Tokeniser t, CharacterReader r) {
    handleDataEndTag(t, r, ScriptData);
}

// Decompor Condicional
private static void readScriptDataDoubleEscapeStart(Tokeniser t, CharacterReader r) {
    handleDataDoubleEscapeTag(t, r, ScriptDataDoubleEscaped, ScriptDataEscaped);
}

// Decompor Condicional
private static void readBeforeAttributeName(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
        // ignore
    } else if (c == '/') {
        t.transition(SelfClosingStartTag);
    } else if (c == '>') {
        t.emitTagPending();
        t.transition(Data);
    } else if (c == nullChar) {
        r.unconsume();
        t.error(this);
        t.tagPending.newAttribute();
        t.transition(AttributeName);
    } else if (c == '"') {
        t.error(this);
        t.tagPending.newAttribute();
        t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
        t.transition(AttributeName);
    } else if (c == '\'') {
        t.error(this);
        t.tagPending.newAttribute();
        t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
        t.transition(AttributeName);
    } else if (c == '=') {
        t.error(this);
        t.tagPending.newAttribute();
        t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
        t.transition(AttributeName);
    } else {
        t.tagPending.newAttribute();
        r.unconsume();
        t.transition(AttributeName);
    }
}

// Decompor Condicional
private static void readAttributeName(Tokeniser t, CharacterReader r) {
    int pos = r.pos();
    String name = r.consumeToAnySorted(attributeNameCharsSorted); // spec deviate - consume and emit nulls in one hit vs stepping
    t.tagPending.appendAttributeName(name, pos, r.pos());

    pos = r.pos();
    char c = r.consume();
    if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
        t.transition(AfterAttributeName);
    } else if (c == '/') {
        t.transition(SelfClosingStartTag);
    } else if (c == '=') {
        t.transition(BeforeAttributeValue);
    } else if (c == '>') {
        t.emitTagPending();
        t.transition(Data);
    } else if (c == eof) {
        t.eofError(this);
        t.transition(Data);
    } else if (c == '"') {
        t.error(this);
        t.tagPending.appendAttributeName(c, pos, r.pos());
    } else if (c == '\'') {
        t.error(this);
        t.tagPending.appendAttributeName(c, pos, r.pos());
    } else if (c == '<') {
        t.error(this);
        t.tagPending.appendAttributeName(c, pos, r.pos());
    } else {
        t.tagPending.appendAttributeName(c, pos, r.pos());
    }
}

// Decompor Condicional
private static void readAfterAttributeName(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    if (c == '\t