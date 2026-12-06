private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    readDoubleEscapeTag(t, r, primary, fallback, false);
}

private static void readDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback, boolean ignoreCase) {
    if (r.matchesAsciiAlpha(ignoreCase)) {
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

private static boolean matchesAsciiAlpha(CharacterReader r, boolean ignoreCase) {
    return ignoreCase ? r.matchesAsciiAlphaIgnoreCase() : r.matchesAsciiAlpha();
}