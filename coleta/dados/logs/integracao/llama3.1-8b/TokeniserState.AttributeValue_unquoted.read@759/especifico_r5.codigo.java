// Extraído de Data
private void readData(Tokeniser t, CharacterReader r) {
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

// Extraído de DataWhitespace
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

// Extraído de CharacterReferenceInData
private void readCharRefInData(Tokeniser t, CharacterReader r) {
    readCharRef(t, Data);
}

// Extraído de Rcdata
private void readRcdata(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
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

// Extraído de CharacterReferenceInRcdata
private void readCharRefInRcdata(Tokeniser t, CharacterReader r) {
    readCharRef(t, Rcdata);
}

// Extraído de Rawtext
private void readRawtext(Tokeniser t, CharacterReader r) {
    readRawData(t, r, this, RawtextLessthanSign);
}

// Extraído de ScriptData
private void readScriptData(Tokeniser t, CharacterReader r) {
    readRawData(t, r, this, ScriptDataLessthanSign);
}

// Extraído de PLAINTEXT
private void readPlainText(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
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

// Extraído de TagOpen
private void readTagOpen(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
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

// Extraído de EndTagOpen
private void readEndTagOpen(Tokeniser t, CharacterReader r) {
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

// Extraído de TagName
private void readTagName(Tokeniser t, CharacterReader r) {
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

// Extraído de RcdataLessthanSign
private void readRcdataLessthanSign(Tokeniser t, CharacterReader r) {
    if (r.matches('/')) {
        t.advanceTransition(RCDATAEndTagOpen);
    } else {
        t.emit('<');
        t.transition(Rcdata);
    }
}

// Extraído de RCDATAEndTagOpen
private void readRCDATAEndTagOpen(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, RCDATAEndTagName, Rcdata);
}

// Extraído de RCDATAEndTagName
private void readRCDATAEndTagName(Tokeniser t, CharacterReader r) {
    handleDataEndTag(t, r, Rcdata);
}

// Extraído de RawtextLessthanSign
private void readRawtextLessthanSign(Tokeniser t, CharacterReader r) {
    if (r.matches('/')) {
        t.advanceTransition(RawtextEndTagOpen);
    } else {
        t.emit('<');
        t.transition(Rawtext);
    }
}

// Extraído de RawtextEndTagOpen
private void readRawtextEndTagOpen(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, RawtextEndTagName, Rawtext);
}

// Extraído de RawtextEndTagName
private void readRawtextEndTagName(Tokeniser t, CharacterReader r) {
    handleDataEndTag(t, r, Rawtext);
}

// Extraído de ScriptDataLessthanSign
private void readScriptDataLessthanSign(Tokeniser t, CharacterReader r) {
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

// Extraído de ScriptDataEndTagOpen
private void readScriptDataEndTagOpen(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEndTagName, ScriptData);
}

// Extraído de ScriptDataEndTagName
private void readScriptDataEndTagName(Tokeniser t, CharacterReader r) {
    handleDataEndTag(t, r, ScriptData);
}

// Extraído de ScriptDataEscapeStart
private void readScriptDataEscapeStart(Tokeniser t, CharacterReader r) {
    if (r.matches('-')) {
        t.emit('-');
        t.advanceTransition(ScriptDataEscapeStartDash);
    } else {
        t.transition(ScriptData);
    }
}

// Extraído de ScriptDataEscapeStartDash
private void readScriptDataEscapeStartDash(Tokeniser t, CharacterReader r) {
    if (r.matches('-')) {
        t.emit('-');
        t.advanceTransition(ScriptDataEscapedDashDash);
    } else {
        t.transition(ScriptData);
    }
}

// Extraído de ScriptDataEscaped
private void readScriptDataEscaped(Tokeniser t, CharacterReader r) {
    if (r.isEmpty()) {
        t.eofError(this);
        t.transition(Data);
        return;
    }

    switch (r.current()) {
        case '-':
            t.emit('-');
            t.advanceTransition(ScriptDataEscapedDash);
            break;
        case '<':
            t.advanceTransition(ScriptDataEscapedLessthanSign);
            break;
        case nullChar:
            t.error(this);
            r.advance();
            t.emit(replacementChar);
            break;
        default:
            String data = r.consumeToAny('-', '<', nullChar);
            t.emit(data);
    }
}

// Extraído de ScriptDataEscapedDash
private void readScriptDataEscapedDash(Tokeniser t, CharacterReader r) {
    if (r.isEmpty()) {
        t.eofError(this);
        t.transition(Data);
        return;
    }

    char c = r.consume();
    switch (c) {
        case '-':
            t.emit(c);
            t.transition(ScriptDataEscapedDashDash);
            break;
        case '<':
            t.transition(ScriptDataEscapedLessthanSign);
            break;
        case nullChar:
            t.error(this);
            t.emit(replacementChar);
            t.transition(ScriptDataEscaped);
            break;
        default:
            t.emit(c);
            t