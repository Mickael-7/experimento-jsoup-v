private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    if (r.isEmpty()) {
        t.eofError(elseTransition);
        t.emit("</");
        t.transition(elseTransition);
        return;
    }

    String name = r.consumeTagName();
    t.tagPending.appendTagName(name);

    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            t.transition(BeforeAttributeName);
            break;
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(elseTransition);
            t.tagPending.appendTagName(replacementChar);
            t.transition(elseTransition);
            break;
        case eof:
            t.eofError(elseTransition);
            t.emitTagPending();
            t.transition(Data);
            break;
        default:
            t.tagPending.appendTagName(c);
            t.transition(elseTransition);
    }
}