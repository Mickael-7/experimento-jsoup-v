// Extrair Função
private static void readData(Tokeniser t, CharacterReader r) {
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

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }

    char c = r.current();
    if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
        r.advance();
        t.tagPending.appendTagName(c);
        return;
    }

    if (t.isAppropriateEndTagToken() && !r.isEmpty()) {
        switch (r.current()) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                r.advance();
                t.transition(BeforeAttributeName);
                return;
            case '/':
                r.advance();
                t.transition(SelfClosingStartTag);
                return;
            case '>':
                r.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
        }
    }

    t.emit("</");
    t.emit(t.tagPending.name());
    t.transition(elseTransition); // reconsume the current character in the text state
}

// Decompor Condicional
private static boolean isCustomEndTagNameChar(char c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
}

private static boolean isProcessingInstructionWhitespace(Tokeniser tokeniser, char c) {
    return c == '\t' || c == '\n' || c == '\r' || c == ' ' || tokeniser.syntax != xml && c == '\f';
}

private static boolean isHtmlProcessingInstructionTarget(char c) {
    return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_';
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private static void readDataWhitespace(Tokeniser t, CharacterReader r) {
    if (StringUtil.isWhitespace(r.current())) {
        t.emit(r.consumeWhitespace());
    } else if (r.current() == '&' && t.isWhitespaceReference()) {
        // whitespace references eg &#32; will extend this run; others will unread until after the whitespace token
        r.advance();
        int[] ref = t.consumeCharacterReference(null, false, false);
        assert ref != null;
        t.emit(ref);
    } else {
        t.transition(Data);
        // splitting before a null could leave a stray space before a later frameset
        if (r.current() != nullChar && t.charPending.data.hasData()) t.emitCharacters();
    }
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

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

// Refatorar o método read da classe TokeniserState
@Override
void read(Tokeniser t, CharacterReader r) {
    char c = r.current();
    switch (this) {
        case Data:
            readData(t, r);
            break;
        case DataWhitespace:
            readDataWhitespace(t, r);
            break;
        case CharacterReferenceInData:
            readCharRef(t, Data);
            break;
        case Rcdata:
            readData(t, r);
            break;
        case CharacterReferenceInRcdata:
            readCharRef(t, Rcdata);
            break;
        case Rawtext:
            readRawData(t, r, Rawtext, RawtextLessthanSign);
            break;
        case ScriptData:
            readRawData(t, r, ScriptData, ScriptDataLessthanSign);
            break;
        case PLAINTEXT:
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
            break;
        case TagOpen:
            readTagOpen(t, r);
            break;
        case EndTagOpen:
            readEndTagOpen(t, r);
            break;
        case TagName:
            readTagName(t, r);
            break;
        case RcdataLessthanSign:
            readRcdataLessthanSign(t, r);
            break;
        case RCDATAEndTagOpen:
            readRCDATAEndTagOpen(t, r);
            break;
        case RCDATAEndTagName:
            readRCDATAEndTagName(t, r);
            break;
        case RawtextLessthanSign:
            readRawtextLessthanSign(t, r);
            break;
        case RawtextEndTagOpen:
            readRawtextEndTagOpen(t, r);
            break;
        case RawtextEndTagName:
            readRawtextEndTagName(t, r);
            break;
        case ScriptDataLessthanSign:
            readScriptDataLessthanSign(t, r);
            break;
        case ScriptDataEndTagOpen:
            readScriptDataEndTagOpen(t, r);
            break;
        case ScriptDataEndTagName:
            readScriptDataEndTagName(t, r);
            break;
        case ScriptDataEscapeStart:
            readScriptDataEscapeStart(t, r);
            break;
        case ScriptDataEscapeStartDash:
            readScriptDataEscapeStartDash(t, r);
            break;
        case ScriptDataEscaped:
            readScriptDataEscaped(t, r);
            break;
        case ScriptDataEscapedDash:
            readScriptDataEscapedDash(t, r);
            break;
        case ScriptDataEscapedDashDash:
            readScriptDataEscapedDashDash(t, r);
            break;
        case ScriptDataEscapedLessthanSign:
            readScriptDataEscapedLessthanSign(t, r);
            break;
        case ScriptDataDoubleEscapeStart:
            readScriptDataDoubleEscapeStart(t, r);
            break;
        case ScriptDataDoubleEscaped:
            readScriptDataDoubleEscaped(t, r);
            break;
        case ScriptDataDoubleEscapedDash:
            readScriptDataDoubleEscapedDash(t,