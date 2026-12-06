private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    // ...
}

private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    // ...
}

private static void readCharRef(Tokeniser t, TokeniserState advance) {
    // ...
}

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    // ...
}

private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    // ...
}

private static void readData(Tokeniser t, CharacterReader r, TokeniserState current) {
    if (r.matches('<')) {
        t.advanceTransition(CharacterReferenceInData);
    } else if (r.matches(' ')) {
        t.emit(r.consumeWhitespace());
    } else if (r.matches('&')) {
        if (t.isWhitespaceReference()) {
            r.advance();
            int[] ref = t.consumeCharacterReference(null, false, false);
            assert ref != null;
            t.emit(ref);
        } else {
            t.transition(CharacterReferenceInData);
        }
    } else {
        String data = r.consumeData();
        t.emit(data);
    }
}

private static void readRcdata(Tokeniser t, CharacterReader r, TokeniserState current) {
    if (r.matches('<')) {
        t.advanceTransition(RcdataLessthanSign);
    } else if (r.matches('&')) {
        t.advanceTransition(CharacterReferenceInRcdata);
    } else if (r.matches(nullChar)) {
        t.error(current);
        r.advance();
        t.emit(replacementChar);
    } else {
        String data = r.consumeData();
        t.emit(data);
    }
}

private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    if (r.matches('<')) {
        t.advanceTransition(advance);
    } else if (r.matches(nullChar)) {
        t.error(current);
        r.advance();
        t.emit(replacementChar);
    } else {
        String data = r.consumeRawData();
        t.emit(data);
    }
}

private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null) {
        t.emit('&');
    } else {
        t.emit(c);
        t.transition(advance);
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

    if (!r.isEmpty()) {
        char c = r.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
            return;
        }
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

private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.dataBuffer.append(Normalizer.asciiLowerCase(name));
        t.emit(name);
        return;
    }

    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
        case '/':
        case '>':
            if (t.dataBuffer.value().equals("script")) {
                t.transition(primary);
            } else {
                t.transition(fallback);
            }
            t.emit(c);
            break;
        default:
            r.unconsume();
            t.transition(fallback);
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

private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();
        switch (c) {
            case '\'':
                subset.append(c);
                if (context == None) context = SingleQuote;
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

private static void readData(Tokeniser t, CharacterReader r, TokeniserState current) {
    if (r.matches('<')) {
        t.advanceTransition(CharacterReferenceInData);
    } else if (r.matches(' ')) {
        t.emit(r.consumeWhitespace());
    } else if (r.matches('&')) {
        if (t.isWhitespaceReference()) {
            r.advance();
            int[] ref = t.consumeCharacterReference(null, false, false);
            assert ref != null;
            t.emit(ref);
        } else {
            t.transition(CharacterReferenceInData);
        }
    } else {
        String data = r.consumeData();
        t.emit(data);
    }
}

private static void readRcdata(Tokeniser t, CharacterReader r, TokeniserState current) {
    if (r.matches('<')) {
        t.advanceTransition(RcdataLessthanSign);
    } else if (r.matches('&')) {
        t.advanceTransition(CharacterReferenceInRcdata);
    } else if (r.matches(nullChar)) {
        t.error(current);
        r.advance();
        t.emit(replacementChar);
    } else {
        String data = r.consumeData();
        t.emit(data);
    }
}

private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    if (r.matches('<')) {