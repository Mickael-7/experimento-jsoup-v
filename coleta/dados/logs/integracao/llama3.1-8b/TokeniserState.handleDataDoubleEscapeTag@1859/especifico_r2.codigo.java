private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    if (r.matchesAsciiAlpha()) {
        handleDataDoubleEscapeTagAlpha(t, r, primary);
    } else {
        handleDataDoubleEscapeTagNonAlpha(t, r, fallback);
    }
}

private static void handleDataDoubleEscapeTagAlpha(Tokeniser t, CharacterReader r, TokeniserState primary) {
    String name = r.consumeLetterSequence();
    t.dataBuffer.append(Normalizer.asciiLowerCase(name));
    t.emit(name);
}

private static void handleDataDoubleEscapeTagNonAlpha(Tokeniser t, CharacterReader r, TokeniserState fallback) {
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