private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    char currentChar = r.current();
    if (isAlpha(currentChar)) {
        String name = r.consumeLetterSequence();
        t.dataBuffer.append(Normalizer.asciiLowerCase(name));
        t.emit(name);
        return;
    }

    char consumedChar = r.consume();
    switch (consumedChar) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
        case '/':
        case '>':
            if (t.dataBuffer.value().equals("script")) {
                t.transition(primary);
            } else {
                t.transition(fallback);
            }
            t.emit(consumedChar);
            break;
        default:
            r.unconsume();
            t.transition(fallback);
    }

    if (t.dataBuffer.value().equals("script")) {
        // Consumed character is not a part of the "script" name
        t.transition(primary);
    }
}

private static boolean isAlpha(char c) {
    return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z';
}