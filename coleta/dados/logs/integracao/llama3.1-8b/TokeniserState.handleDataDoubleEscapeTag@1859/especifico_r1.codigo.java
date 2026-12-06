private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    int c = r.current();
    if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z') {
        t.dataBuffer.append(Normalizer.asciiLowerCase(c));
        t.emit(c);
        return;
    }

    switch (c) {
        case '/':
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            break;
        case '>':
            t.transition(fallback);
            t.emit(c);
            break;
        default:
            t.transition(fallback);
            t.emit(c);
    }
}

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    int c = r.current();
    if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z') {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    int c = r.current();
    if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z') {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }

    if (!r.isEmpty()) {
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

private static boolean isCustomEndTagNameChar(int c) {
    return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
}

private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    int c = r.current();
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