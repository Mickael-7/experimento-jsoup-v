private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    String tagName = r.consumeTagName();
    t.tagPending.appendTagName(tagName);

    if (r.matchesAsciiAlpha()) {
        r.advance();
        t.tagPending.appendTagName(r.current());
    } else if (r.matches('/')) {
        r.advance();
        t.tagPending.selfClosing = true;
    } else if (r.matches('>')) {
        t.emitTagPending();
        t.transition(Data);
    } else if (r.matchesAny('\t', '\n', '\r', '\f', ' ')) {
        t.transition(BeforeAttributeName);
    } else {
        t.tagPending.appendTagName(replacementChar);
        t.transition(elseTransition);
    }
}