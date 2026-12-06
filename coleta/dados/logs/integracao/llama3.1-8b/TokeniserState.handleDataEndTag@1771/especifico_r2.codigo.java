private static boolean isAppropriateEndTagPrefix(char c) {
    return c != '<' && c != '/' && !StringUtil.isWhitespace(c);
}

private static boolean isAppropriateEndTagToken() {
    return r.isEmpty() || r.current() == '/' || r.current() == '>' || r.current() == '\t' || r.current() == '\n' || r.current() == '\r' || r.current() == '\f' || r.current() == ' ';
}

private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
    } else {
        char c = r.current();
        if (isCustomEndTagNameChar(c) && isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
        } else if (isAppropriateEndTagToken() && !r.isEmpty()) {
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
}