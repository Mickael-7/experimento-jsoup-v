enum TokeniserState {
    // ...

    private static final String replacementStr = String.valueOf(Tokeniser.replacementChar);

    abstract void read(Tokeniser t, CharacterReader r);

    // ...

    private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.tagPending.appendTagName(name);
            return;
        }

        if (!r.isEmpty()) {
            char c = r.current();
            if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
                r.advance();
                t.tagPending.appendTagName(c);
                return;
            }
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
        t.transition(elseTransition);
    }

    // ...

    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null) {
            t.emit("&");
        } else {
            t.emit(c);
        }
        t.transition(advance);
    }

    // ...

    private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
        if (r.matchesAsciiAlpha()) {
            t.createTagPending(false);
            t.transition(endTagNameState);
        } else {
            t.emit("</");
            t.transition(textState);
        }
    }

    // ...
}

class Tokeniser {
    // ...

    private void advanceTransition(TokeniserState state) {
        currentTransition = state;
        state.read(this, reader);
    }

    // ...

    private int consumeCharacterReference(char quote, boolean allowQuoted, boolean allowUnquoted) {
        int pos = reader.pos();
        int ref = CharacterReference.consume(reader, quote, allowQuoted, allowUnquoted);
        if (ref != null) {
            // ...
        }
        return ref;
    }

    // ...

    private void createTagPending(boolean startTag) {
        tagPending = new TagPending(startTag);
    }

    // ...

    private void emitTagPending() {
        if (tagPending != null) {
            // ...
        }
    }

    // ...

    private void emitCommentPending() {
        if (commentPending != null) {
            // ...
        }
    }

    // ...

    private void emitDoctypePending() {
        if (doctypePending != null) {
            // ...
        }
    }

    // ...
}

class CharacterReader {
    // ...

    private char current() {
        return buffer[pos++];
    }

    private void advance() {
        pos++;
    }

    private void consume() {
        char c = current();
        advance();
        return c;
    }

    private String consumeData() {
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = current();
            if (c == '<' || c == '&' || c == '\0') {
                break;
            }
            sb.append(c);
            advance();
        }
        return sb.toString();
    }

    private String consumeTo(char c) {
        StringBuilder sb = new StringBuilder();
        while (true) {
            char ch = current();
            if (ch == c) {
                break;
            }
            sb.append(ch);
            advance();
        }
        return sb.toString();
    }

    private String consumeToAny(char... chars) {
        StringBuilder sb = new StringBuilder();
        while (true) {
            char ch = current();
            for (char c : chars) {
                if (ch == c) {
                    break;
                }
            }
            if (ch == '\0') {
                break;
            }
            sb.append(ch);
            advance();
        }
        return sb.toString();
    }

    // ...
}

class TagPending {
    // ...

    private void appendTagName(String name) {
        // ...
    }

    // ...
}

class CommentPending {
    // ...

    private void append(String text) {
        // ...
    }

    // ...
}

class DoctypePending {
    // ...

    private void append(String text) {
        // ...
    }

    // ...
}