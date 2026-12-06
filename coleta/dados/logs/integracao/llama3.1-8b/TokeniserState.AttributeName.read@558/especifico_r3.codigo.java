// Extrai a função para processar os caracteres em Data
private static void processDataChar(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(this); // NOT replacement character (oddly?)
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

// Extrai a função para processar os caracteres em DataWhitespace
private static void processWhitespaceChar(Tokeniser t, CharacterReader r) {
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

// Extrai a função para processar os caracteres em CharacterReferenceInData
private static void processCharacterReferenceInData(Tokeniser t, CharacterReader r) {
    readCharRef(t, Data);
}

// Extrai a função para processar os caracteres em CharacterReferenceInRcdata
private static void processCharacterReferenceInRcdata(Tokeniser t, CharacterReader r) {
    readCharRef(t, Rcdata);
}

// Extrai a função para processar os caracteres em Rcdata
private static void processRcdataChar(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '&':
            t.advanceTransition(CharacterReferenceInRcdata);
            break;
        case '<':
            t.advanceTransition(RcdataLessthanSign);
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
            break;
    }
}

// Extrai a função para processar os caracteres em Rawtext
private static void processRawtextChar(Tokeniser t, CharacterReader r) {
    readRawData(t, r, this, RawtextLessthanSign);
}

// Extrai a função para processar os caracteres em ScriptData
private static void processScriptDataChar(Tokeniser t, CharacterReader r) {
    readRawData(t, r, this, ScriptDataLessthanSign);
}

// Extrai a função para processar os caracteres em PLAINTEXT
private static void processPlainTextChar(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case nullChar:
            t.error(this);
            r.advance();
            t.emit(replacementChar);
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            String data = r.consumeTo(nullChar);
            t.emit(data);
            break;
    }
}

// Extrai a função para processar os caracteres em TagOpen
private static void processTagOpenChar(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (c) {
        case '!':
            t.advanceTransition(MarkupDeclarationOpen);
            break;
        case '/':
            t.advanceTransition(EndTagOpen);
            break;
        case '?':
            t.advanceTransition(ProcessingInstructionOpen);
            break;
        default:
            if (r.matchesAsciiAlpha()) {
                t.createTagPending(true);
                t.transition(TagName);
            } else {
                t.error(this);
                t.emit('<'); // char that got us here
                t.transition(Data);
            }
            break;
    }
}

// Extrai a função para processar os caracteres em EndTagOpen
private static void processEndTagOpenChar(Tokeniser t, CharacterReader r) {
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

// Extrai a função para processar os caracteres em TagName
private static void processTagNameChar(Tokeniser t, CharacterReader r) {
    // previous TagOpen state did NOT consume, will have a letter char in current
    String tagName = r.consumeTagName();
    t.tagPending.appendTagName(tagName);

    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            t.transition(BeforeAttributeName);
            break;
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar: // replacement
            t.tagPending.appendTagName(replacementStr);
            break;
        case eof: // should emit pending tag?
            t.eofError(this);
            t.transition(Data);
            break;
        default: // buffer underrun
            t.tagPending.appendTagName(c);
    }
}

// Extrai a função para processar os caracteres em RcdataLessthanSign
private static void processRcdataLessthanSignChar(Tokeniser t, CharacterReader r) {
    if (r.matches('/')) {
        t.advanceTransition(RCDATAEndTagOpen);
    } else {
        t.emit('<');
        t.transition(Rcdata);
    }
}

// Extrai a função para processar os caracteres em RawtextLessthanSign
private static void processRawtextLessthanSignChar(Tokeniser t, CharacterReader r) {
    if (r.matches('/')) {
        t.advanceTransition(RawtextEndTagOpen);
    } else {
        t.emit('<');
        t.transition(Rawtext);
    }
}

// Extrai a função para processar os caracteres em ScriptDataLessthanSign
private static void processScriptDataLessthanSignChar(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '/':
            r.advance();
            t.transition(ScriptDataEndTagOpen);
            break;
        case '!':
            r.advance();
            t.emit("<!");
            t.transition(ScriptDataEscapeStart);
            break;
        default:
            t.emit('<');
            t.transition(ScriptData);
    }
}

// Extrai a função para processar os caracteres em ScriptDataEndTagOpen
private static void processScriptDataEndTagOpenChar(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEndTagName, ScriptData);
}

// Extrai a função para processar os caracteres em BeforeAttributeName
private static void processBeforeAttributeNameChar(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            break; // ignore whitespace
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            r.unconsume();
            t.error(this);
            t.tagPending.newAttribute();
            t.transition(AttributeName);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '=':
            t.error(this);
            t.tagPending.newAttribute();
            t.tagPending.appendAttributeName(c, r.pos()-1, r.pos());
            t.transition(AttributeName);
            break;
        default: // A-Z, anything else
            t.tagPending.newAttribute();
            r.unconsume();
            t.transition(AttributeName);
    }
}

// Extrai a função para processar os caracteres em AttributeName
private static void processAttributeNameChar(Tokeniser t, CharacterReader r) {
    int pos = r.pos();
    String name = r.consumeToAnySorted(attributeNameCharsSorted); // spec deviate - consume and emit nulls in one hit vs stepping
    t.tagPending.appendAttributeName(name, pos, r.pos());

    pos = r.pos();
    char c = r.consume();