enum TokeniserState {
    // ...

    ScriptDataDoubleEscapeStart {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataDoubleEscaped, ScriptDataEscaped);
        }
    },

    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (c == '/' || c == '>') {
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            return;
        }

        t.transition(fallback);
        r.unconsume();
    }
}

enum TokeniserState {
    // ...

    ScriptDataDoubleEscapeEnd {
        @Override void read(Tokeniser t, CharacterReader r) {
            handleDataDoubleEscapeTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
        }
    },

    // ...
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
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
        t.transition(fallback); // reconsume the current character in the text state
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (c == '<' || c == '/' || c == '>') {
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            return;
        }

        t.transition(fallback);
        r.unconsume();
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (c == '/' || c == '>') {
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            return;
        }

        t.transition(fallback);
        r.unconsume();
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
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
        t.transition(fallback); // reconsume the current character in the text state
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (c == '/' || c == '>') {
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            return;
        }

        t.transition(fallback);
        r.unconsume();
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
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
        t.transition(fallback); // reconsume the current character in the text state
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (c == '<' || c == '/' || c == '>') {
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            return;
        }

        t.transition(fallback);
        r.unconsume();
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (c == '/' || c == '>') {
            if (t.dataBuffer.value().equals("script"))
                t.transition(primary);
            else
                t.transition(fallback);
            t.emit(c);
            return;
        }

        t.transition(fallback);
        r.unconsume();
    }
}

enum TokeniserState {
    // ...

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.dataBuffer.append(Normalizer.asciiLowerCase(name));
            t.emit(name);
            return;
        }

        char c = r.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            r.advance();
            t.tagPending.appendTagName(c);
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