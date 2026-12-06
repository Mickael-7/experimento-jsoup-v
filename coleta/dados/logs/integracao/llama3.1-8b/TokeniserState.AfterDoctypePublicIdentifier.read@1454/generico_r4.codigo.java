package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.DocumentType;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    // ...

    Data {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readData(t, r, this, CharacterReferenceInData, TagOpen);
        }
    },
    // ...

    private static void readData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState charRef, TokeniserState tagOpen) {
        switch (r.current()) {
            case '&':
                t.advanceTransition(charRef);
                break;
            case '<':
                t.advanceTransition(tagOpen);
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
    },

    // ...

    private static void readCharRef(Tokeniser t, CharacterReader r, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }
}

private static void readData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState charRef, TokeniserState tagOpen) {
    // ...
}

private static void readCharRef(Tokeniser t, CharacterReader r, TokeniserState advance) {
    // ...
}