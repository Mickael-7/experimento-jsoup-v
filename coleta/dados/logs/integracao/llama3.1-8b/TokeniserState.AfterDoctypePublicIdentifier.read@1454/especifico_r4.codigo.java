// Função para ler um caractere de referência em um estado específico.
private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
}

// Função para ler um caractere de referência em um estado específico.
private static void readCharRefInRcdata(Tokeniser t, TokeniserState advance) {
    readCharRef(t, advance);
}

// Função para ler dados brutos em um estado específico.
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

// Função para ler dados brutos em um estado específico.
private static void readRawDataInRawtext(Tokeniser t, CharacterReader r, TokeniserState current) {
    readRawData(t, r, current, RawtextEndTagOpen);
}

// Função para ler dados brutos em um estado específico.
private static void readRawDataInScriptdata(Tokeniser t, CharacterReader r, TokeniserState current) {
    readRawData(t, r, current, ScriptDataEndTagOpen);
}

// Função para ler dados brutos em um estado específico.
private static void readRawDataInCdata(Tokeniser t, CharacterReader r) {
    String data = r.consumeToAny(']', nullChar);
    t.dataBuffer.append(data);
    if (r.current() == nullChar) {
        if (t.syntax != xml) t.error(this);
        t.dataBuffer.append(r.consume()); // tree building decides whether to replace or remove nulls
        return;
    }
    if (r.matchConsume("]]>") || r.isEmpty()) {
        t.emit(new Token.CData(t.dataBuffer.value()));
        t.transition(Data);
    } else if (r.matches(']')) {
        t.dataBuffer.append(r.consume());
    } // otherwise, buffer underrun, stay in data section
}

// Função para ler dados brutos em um estado específico.
private static void readRawDataInPlainToken(Tokeniser t, CharacterReader r) {
    switch (r.current()) {
        case '<':
            t.advanceTransition(RawtextEndTagOpen);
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
            String data = r.consumeTo(nullChar);
            t.emit(data);
            break;
    }
}

// Função para ler um end-tag em um estado específico.
private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInRcdata(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, RCDATAEndTagName, Rcdata);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInRawtext(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, RawtextEndTagName, Rawtext);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdata(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEndTagName, ScriptData);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInPlainToken(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, PLAINTEXT, Data);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataEscaped(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscaped(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapedDashDash(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapedLessthanSign(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapeEnd(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapeStart(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataEscapedLessthanSign(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataEscapedDashDash(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataEscapedDash(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataEscaped(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapedDashDash(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapedLessthanSign(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapedDash(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscaped(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapedStart(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapeEnd(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataDoubleEscapeStart(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataDoubleEscapedEnd, ScriptDataDoubleEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdataEscapedDashDash(Tokeniser t, CharacterReader r) {
    readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
}

// Função para ler um end-tag em um estado específico.
private static void readEndTagInScriptdata