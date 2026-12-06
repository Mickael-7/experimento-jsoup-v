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
                return handleWhitespace(r, t, elseTransition);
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

    return readEndTagOrFail(t, r, t.tagPending, elseTransition);
}

private static void handleWhitespace(CharacterReader r, Tokeniser t, TokeniserState elseTransition) {
    if (r.consumeWhitespace().length == 0) {
        t.transition(elseTransition);
    }
}

private static void readEndTagOrFail(Tokeniser t, CharacterReader r, TokenData tagPending, TokeniserState elseTransition) {
    t.emit("</");
    t.emit(tagPending.name());
    t.transition(elseTransition); // reconsume the current character in the text state
}

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.transition(textState);
    }
}

private static boolean isCustomEndTagNameChar(char c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
}

private static boolean isWhitespace(char c) {
    return c == '\t' || c == '\n' || c == '\r' || c == ' ';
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
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            break;
        default:
            r.unconsume();
            t.transition(fallback);
    }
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

private static void readCharRef(Tokeniser t, TokeniserState advance) {
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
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

private static void readEndTagOrFail(Tokeniser t, CharacterReader r, TokenData tagPending, TokeniserState elseTransition) {
    t.emit("</");
    t.emit(tagPending.name());
    t.transition(elseTransition); // reconsume the current character in the text state
}

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.transition(textState);
    }
}

private static boolean isCustomEndTagNameChar(char c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
}

private static boolean isWhitespace(char c) {
    return c == '\t' || c == '\n' || c == '\r' || c == ' ';
}

private static boolean isAppropriateEndTagPrefix(char c) {
    return c == '<' || c == '/' || c == '>';
}

private static boolean isAppropriateEndTagToken() {
    return false;
}

private static void emitTagPending(Tokeniser t) {
    t.emit(t.tagPending);
    t.tagPending = null;
}

private static void emitCommentPending(Tokeniser t) {
    t.emit(t.commentPending);
    t.commentPending = null;
}

private static void emitDoctypePending(Tokeniser t) {
    t.emit(t.doctypePending);
    t.doctypePending = null;
}

private static void emitPiPending(Tokeniser t) {
    t.emit(t.piPending);
    t.piPending = null;
}

private static void emitCharacters(Tokeniser t) {
    t.emit(t.charPending.data);
    t.charPending = null;
}