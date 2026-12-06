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
    t.transition(elseTransition);
}

private static boolean isCustomEndTagNameChar(char c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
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

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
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