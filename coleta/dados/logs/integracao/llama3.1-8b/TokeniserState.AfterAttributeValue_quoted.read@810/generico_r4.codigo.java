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
    // ... (remaining states)

    AfterAttributeValue_quoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeValue_quoted(t, r);
        }
    };

    private static void readAfterAttributeValue_quoted(Tokeniser t, CharacterReader r) {
        char c = r.consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                t.transition(BeforeAttributeName);
                break;
            case '/':
                t.transition(SelfClosingStartTag);
                break;
            case '>':
                t.emitTagPending();
                t.transition(Data);
                break;
            case eof:
                t.eofError(this);
                t.transition(Data);
                break;
            default:
                r.unconsume();
                t.error(this);
                t.transition(BeforeAttributeName);
        }
    }
}