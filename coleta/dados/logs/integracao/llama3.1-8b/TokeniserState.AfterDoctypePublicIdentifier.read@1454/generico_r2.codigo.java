package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    // ... (rest of the enum remains the same)

    Data {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readState(t, r, this, CharacterReferenceInData);
        }
    },
    DataWhitespace {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readWhitespaceState(t, r, this, CharacterReferenceInData);
        }
    },
    // ... (rest of the enum remains the same)

    private static void readState(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
        switch (r.current()) {
            case '&':
                t.advanceTransition(advance);
                break;
            case '<':
                t.advanceTransition(TagOpen);
                break;
            case nullChar:
                t.error(current);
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

    private static void readWhitespaceState(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
        char c = r.current();
        if (StringUtil.isWhitespace(c)) {
            t.emit(r.consumeWhitespace());
        } else {
            t.transition(advance);
            // splitting before a null could leave a stray space before a later frameset
            if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
        }
    }

    // ... (rest of the enum remains the same)
}

class Tokeniser {
    // ... (rest of the class remains the same)

    private void advanceTransition(TokeniserState state) {
        this.currentState = state;
        state.read(this, reader);
    }

    private void emit(String data) {
        // ... (emit logic remains the same)
    }

    private void emit(char c) {
        emit(String.valueOf(c));
    }

    // ... (rest of the class remains the same)
}

class CharacterReader {
    // ... (rest of the class remains the same)

    private String consumeData() {
        return consume(r -> r.matchesAny('<', '&', nullChar));
    }

    private String consumeWhitespace() {
        return consume(r -> r.matchesAny('\t', '\n', '\r', '\f', ' '));
    }

    private String consumeTagName() {
        return consume(r -> r.matchesAsciiAlpha());
    }

    private String consumeTo(char c) {
        return consume(r -> r.matches(c));
    }

    private String consumeToAny(char... chars) {
        return consume(r -> r.matchesAny(chars));
    }

    private String consumeAttributeQuoted(boolean isSingleQuoted) {
        return consume(r -> r.matches(isSingleQuoted ? '\'' : '"'));
    }

    private String consumeRawData() {
        return consume(r -> r.matchesAny('<', '&', nullChar));
    }

    private String consumeLetterSequence() {
        return consume(r -> r.matchesAsciiAlpha());
    }

    private String consumeMatching(Predicate<Character> predicate) {
        return consume(r -> r.matchesAny(predicate));
    }

    private String consumeData() {
        return consume(r -> r.matchesAny('<', '&', nullChar));
    }

    private String consume(String predicate) {
        int start = reader.pos();
        while (true) {
            char c = reader.current();
            if (predicate.test(c)) {
                reader.advance();
            } else if (c == nullChar || c == eof) {
                return reader.consumeToAny(start);
            } else {
                return reader.consumeToAny(start, c);
            }
        }
    }

    private String consumeToAny(int start, char c) {
        return reader.consumeToAny(start, c);
    }

    private String consumeToAny(int start) {
        return reader.consumeToAny(start);
    }
}