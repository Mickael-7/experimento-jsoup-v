// Criação de novos métodos para lidar com cada estado de transição
void readData(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '&':
            t.advanceTransition(CharacterReferenceInData);
            break;
        case '<':
            t.advanceTransition(TagOpen);
            break;
        case nullChar:
            t.error(this);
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

void readDataWhitespace(Tokeniser t, CharacterReader r) {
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

// ...

// Chamada dos novos métodos no método read(Tokeniser, CharacterReader)
@Override
void read(Tokeniser t, CharacterReader r) {
    switch (this) {
        case Data:
            readData(t, r);
            break;
        case DataWhitespace:
            readDataWhitespace(t, r);
            break;
        // ...
    }
}

void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }

    // ...
}

void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
    handleDataEndTag(t, r, textState);
}