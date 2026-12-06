public enum TokeniserState {
    // ... (rest of the enum remains the same)

    private void read(Tokeniser t, CharacterReader r) {
        // ... (rest of the method remains the same)
    }

    public static class ReaderHelper {
        public static void ignoreWhitespace(CharacterReader r) {
            while (true) {
                char c = r.current();
                if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
                    r.advance();
                } else {
                    return;
                }
            }
        }

        public static void ignoreNullChar(CharacterReader r) {
            if (r.current() == nullChar) {
                r.advance();
            }
        }

        public static void ignoreEof(CharacterReader r) {
            if (r.current() == eof) {
                r.advance();
            }
        }
    }
}

// ... (rest of the class remains the same)

public class Tokeniser {
    // ... (rest of the class remains the same)

    public void transition(TokeniserState state) {
        this.state = state;
    }

    public void advanceTransition(TokeniserState state) {
        this.state = state;
    }

    public void error(TokeniserState state) {
        this.state = state;
        this.errors.add(state);
    }

    public void emit(String data) {
        this.dataBuffer.append(data);
    }

    public void emitCommentPending() {
        this.emitCommentPending();
    }

    public void emitDoctypePending() {
        this.emitDoctypePending();
    }

    public void emitPiPending() {
        this.emitPiPending();
    }

    public void emitTagPending() {
        this.emitTagPending();
    }

    public void emitCharacters() {
        this.emitCharacters();
    }
}

public class CharacterReader {
    // ... (rest of the class remains the same)

    public char consume() {
        if (this.pos >= this.buffer.length) {
            return eof;
        }
        return this.buffer[this.pos++];
    }

    public char current() {
        return this.pos < this.buffer.length ? this.buffer[this.pos] : eof;
    }

    public void advance() {
        this.pos++;
    }

    public void advance(int count) {
        this.pos += count;
    }

    public void consume(int count) {
        this.pos += count;
    }
}

// Refactored read method for each state
public enum TokeniserState {
    Data {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case '&':
                    t.advanceTransition(CharacterReferenceInData);
                    break;
                case '<':
                    t.advanceTransition(TagOpen);
                    break;
                case nullChar:
                    t.error(this); // NOT replacement character (oddly?)
                    t.emit(r.consume());
                    break;
                case eof:
                    t.emit(new Token.EOF());
                    break;
                default:
                    String data = r.consumeData();
                    t.emit(data);
                    break;
            }
        }
    },

    // ... (rest of the enum remains the same)

    CharacterReferenceInData {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },

    // ... (rest of the enum remains the same)
}

// New methods for handling common tasks
public enum TokeniserState {
    // ... (rest of the enum remains the same)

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
        t.transition(elseTransition); // reconsume the current character in the text state
    }

    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }

    // ... (rest of the enum remains the same)
}