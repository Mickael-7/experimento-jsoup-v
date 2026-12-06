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
    // ... (mantém as demais enum states)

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
                t.readData(r);
                break;
        }
    }

    // ... (mantém as demais enum states)

    private void readData(CharacterReader r) {
        switch (this) {
            case Data:
                t.emit(r.consumeData());
                break;
            case Rcdata:
                t.emit(r.consumeData());
                break;
            case Rawtext:
                t.readRawData(r, this, RawtextLessthanSign);
                break;
            case PLAINTEXT:
                t.emit(r.consumeTo(nullChar));
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + this);
        }
    }

    private void readRawData(CharacterReader r, TokeniserState current, TokeniserState advance) {
        switch (r.current()) {
            case '<':
                t.advanceTransition(advance);
                break;
            case nullChar:
                t.error(current);
                r.advance();
                t.emit(replacementChar);
                break;
            case eof:
                t.emit(new Token.EOF());
                break;
            default:
                t.emit(r.consumeRawData());
                break;
        }
    }

    private void readCharRef(Tokeniser t, CharacterReader r) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
    }

    private void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.tagPending.appendTagName(name);
            return;
        }

        // ... (mantém as demais lógica)
    }

    private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        // ... (mantém as demais lógica)
    }
}

// ... (mantém as demais enum states)

void readData(CharacterReader r) {
    // ... (implementação)
}

void readRawData(CharacterReader r, TokeniserState current, TokeniserState advance) {
    // ... (implementação)
}

void readCharRef(Tokeniser t, CharacterReader r) {
    // ... (implementação)
}

void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    // ... (implementação)
}

void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    // ... (implementação)
}