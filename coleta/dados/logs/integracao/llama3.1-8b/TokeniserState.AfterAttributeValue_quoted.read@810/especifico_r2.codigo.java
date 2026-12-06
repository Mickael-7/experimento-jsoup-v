// Extrair Função: readCharRef
private void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
}

// Extrair Função: readRawData
private void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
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

// Extrair Função: readEndTag
private void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

// Extrair Função: readDoctypeInternalSubset
private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();
        switch (c) {
            case '\'':
                subset.append(c);
                if  (context == None) context = SingleQuote;
                else if (context == SingleQuote) context = None;
                break;
            case '"':
                subset.append(c);
                if (context == None) context = DoubleQuote;
                else if (context == DoubleQuote) context = None;
                break;
            case '<':
                subset.append(c);
                if (context == None) {
                    if (r.matchConsume("!--")) {
                        subset.append("!--");
                        context = Comment;
                    } else if (r.matchConsume("?")) {
                        subset.append('?');
                        context = ProcessingInstruction;
                    }
                }
                break;
            case '-':
                subset.append(c);
                if (context == Comment && r.matchConsume("->")) {
                    subset.append("->");
                    context = None;
                }
                break;
            case '?':
                subset.append(c);
                if (context == ProcessingInstruction && r.matches('>')) {
                    r.advance();
                    subset.append('>');
                    context = None;
                }
                break;
            case ']':
                if (context == None) {
                    String ws = r.consumeMatching(StringUtil::isWhitespace);
                    if (r.matches('>')) {
                        r.advance();
                        t.emitDoctypePending();
                        t.transition(Data);
                        return;
                    }
                    subset.append(c);
                    subset.append(ws);
                    break;
                }
                subset.append(c);
                break;
            case nullChar:
                t.error(current);
                subset.append(replacementChar);
                break;
            case eof:
                t.eofError(current);
                t.emitDoctypePending();
                t.transition(Data);
                return;
            default:
                subset.append(c);
                break;
        }
    }
}

// Decompor Condicional: readCharRef
private void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c != null) {
        t.emit(c);
        t.transition(advance);
    } else {
        t.emit('&');
    }
}

// Decompor Condicional: readRawData
private void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    char c = r.current();
    switch (c) {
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

// Decompor Condicional: readEndTag
private void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    char c = r.current();
    if (c == '<') {
        t.emit("</");
        t.transition(textState);
    } else if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    }
}

// Decompor Condicional: readDoctypeInternalSubset
private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.current();
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    switch (c) {
        case '\'':
            subset.append(c);
            context = SingleQuote;
            break;
        case '"':
            subset.append(c);
            context = DoubleQuote;
            break;
        case '<':
            subset.append(c);
            if (r.matchConsume("!--")) {
                subset.append("!--");
                context = Comment;
            } else if (r.matchConsume("?")) {
                subset.append('?');
                context = ProcessingInstruction;
            }
            break;
        case '-':
            subset.append(c);
            if (context == Comment && r.matchConsume("->")) {
                subset.append("->");
                context = None;
            }
            break;
        case '?':
            subset.append(c);
            if (context == ProcessingInstruction && r.matches('>')) {
                r.advance();
                subset.append('>');
                context = None;
            }
            break;
        case ']':
            if (context == None) {
                String ws = r.consumeMatching(StringUtil::isWhitespace);
                if (r.matches('>')) {
                    r.advance();
                    t.emitDoctypePending();
                    t.transition(Data);
                    return;
                }
                subset.append(c);
                subset.append(ws);
                break;
            }
            subset.append(c);
            break;
        case nullChar:
            t.error(current);
            subset.append(replacementChar);
            break;
        case eof:
            t.eofError(current);
            t.emitDoctypePending();
            t.transition(Data);
            return;
        default:
            subset.append(c);
            break;
    }
}

// Decompor Condicional: readCharRef
private void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c != null) {
        t.emit(c);
        t.transition(advance);
    } else {
        t.emit('&');
    }
}

// Decompor Condicional: readRawData
private void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    char c = r.current();
    switch (c) {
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

// Decompor Condicional: readEndTag
private void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    char c = r.current();
    if (c == '<') {
        t.emit("</");
        t.transition(textState);
    } else if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    }
}

// Decompor Condicional: readDoctypeInternalSubset
private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    char c = r.current();
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    switch (c) {
        case '\'':
            subset.append(c);
            context = SingleQuote;
            break;
        case '"':
            subset.append(c);
            context = DoubleQuote;
            break;
        case '<':
            subset.append(c);
            if (r.matchConsume("!--")) {
                subset.append("!--");
                context = Comment;
            } else if (r.matchConsume("?")) {
                subset.append('?');
                context = ProcessingInstruction;
            }
            break;
        case '-':
            subset.append(c);
            if (context == Comment && r.matchConsume("->")) {
                subset.append("->");
                context = None;
            }
            break;
        case '?':
            subset.append(c);
            if (context == ProcessingInstruction && r.matches('>')) {
                r.advance();
                subset.append('>');
                context = None;
            }
            break;
        case ']':
            if (context == None) {
                String ws = r.consumeMatching(StringUtil::isWhitespace);
                if (