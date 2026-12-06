private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }

    char c = r.current();
    if (isCustomEndTagNameChar(c)) {
        if (t.isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
            return;
        }
    }

    if (t.isAppropriateEndTagToken() && !r.isEmpty()) {
        if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
            r.advance();
            t.transition(BeforeAttributeName);
            return;
        } else if (c == '/') {
            r.advance();
            t.transition(SelfClosingStartTag);
            return;
        } else if (c == '>') {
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