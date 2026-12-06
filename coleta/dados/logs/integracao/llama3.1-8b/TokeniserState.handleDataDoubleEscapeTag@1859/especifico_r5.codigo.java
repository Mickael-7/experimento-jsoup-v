private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.dataBuffer.append(Normalizer.asciiLowerCase(name));
        t.emit(name);
        return;
    }

    if (t.dataBuffer.value().equals("script")) {
        return handleScriptTag(t, r, primary);
    }

    return handleFallback(t, r, fallback);
}

private static void handleScriptTag(Tokeniser t, CharacterReader r, TokeniserState primary) {
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
        case '/':
        case '>':
            t.transition(primary);
            t.emit(c);
            break;
        default:
            r.unconsume();
            t.transition(primary);
    }
}

private static void handleFallback(Tokeniser t, CharacterReader r, TokeniserState fallback) {
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
        case '/':
        case '>':
            t.transition(fallback);
            t.emit(c);
            break;
        default:
            r.unconsume();
            t.transition(fallback);
    }
}