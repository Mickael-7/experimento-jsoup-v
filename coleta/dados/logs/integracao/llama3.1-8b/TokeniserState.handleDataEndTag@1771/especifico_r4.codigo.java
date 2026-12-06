private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    boolean matchesAlpha = r.matchesAsciiAlpha();
    boolean matchesCustomEndTagChar = isCustomEndTagNameChar(r.current());

    if (matchesAlpha) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }

    if (matchesCustomEndTagChar && t.isAppropriateEndTagPrefix(r.current())) {
        r.advance();
        t.tagPending.appendTagName(r.current());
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

private static boolean isAppropriateEndTagPrefix(char c) {
    return isCustomEndTagNameChar(c) && t.isAppropriateEndTagToken();
}

private static boolean isAppropriateEndTagToken() {
    return t.tagPending.name().equals("script");
}