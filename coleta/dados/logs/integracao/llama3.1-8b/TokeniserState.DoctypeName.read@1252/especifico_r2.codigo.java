private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    boolean isLessThan = r.current() == '<';
    boolean isNullChar = r.current() == nullChar;
    boolean isEOF = r.current() == eof;

    if (isLessThan) {
        t.advanceTransition(advance);
    } else if (isNullChar) {
        t.error(current);
        r.advance();
        t.emit(replacementChar);
    } else if (isEOF) {
        t.emit(new Token.EOF());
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
    }
    t.transition(advance);
}

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    boolean isAlpha = r.matchesAsciiAlpha();

    if (isAlpha) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    boolean isAlpha = r.matchesAsciiAlpha();

    if (isAlpha) {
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
    t.transition(elseTransition);
}

private static boolean isCustomEndTagNameChar(char c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
}

private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    boolean isSingleQuote = false;
    boolean isDoubleQuote = false;
    boolean isComment = false;
    boolean isProcessingInstruction = false;

    byte context = 0;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = r.consume();

        switch (c) {
            case '\'':
                subset.append(c);
                if (context == 0) context = 1;
                else if (context == 1) context = 0;
                isSingleQuote = true;
                break;
            case '"':
                subset.append(c);
                if (context == 0) context = 2;
                else if (context == 2) context = 0;
                isDoubleQuote = true;
                break;
            case '<':
                subset.append(c);
                if (context == 0) {
                    if (r.matchConsume("!--")) {
                        subset.append("!--");
                        context = 3;
                    } else if (r.matchConsume("?")) {
                        subset.append('?');
                        context = 4;
                    }
                }
                break;
            case '-':
                subset.append(c);
                if (context == 3 && r.matchConsume("->")) {
                    subset.append("->");
                    context = 0;
                }
                break;
            case '?':
                subset.append(c);
                if (context == 4 && r.matches('>')) {
                    r.advance();
                    subset.append('>');
                    context = 0;
                }
                break;
            case ']':
                if (context == 0) {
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