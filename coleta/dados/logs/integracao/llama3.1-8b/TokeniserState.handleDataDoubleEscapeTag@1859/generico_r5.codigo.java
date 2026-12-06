private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    String dataBufferValue = t.dataBuffer.value();
    if (dataBufferValue.equals("script")) {
        t.transition(primary);
    } else {
        t.transition(fallback);
    }
}

private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    String dataBufferValue = t.dataBuffer.value();
    if (dataBufferValue.equals("script")) {
        t.transition(primary);
    } else {
        t.transition(fallback);
    }
    // The rest of the original method remains the same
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

private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    String dataBufferValue = t.dataBuffer.value();
    if (dataBufferValue.equals("script")) {
        t.transition(primary);
    } else {
        t.transition(fallback);
    }
    // The rest of the original method remains the same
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

private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    if (t.dataBuffer.value().equals("script")) {
        t.transition(primary);
    } else {
        t.transition(fallback);
    }
    // The rest of the original method remains the same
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

private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
    if (t.dataBuffer.value().equals("script")) {
        t.transition(primary);
    } else {
        t.transition(fallback);
    }
    // The rest of the original method remains the same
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