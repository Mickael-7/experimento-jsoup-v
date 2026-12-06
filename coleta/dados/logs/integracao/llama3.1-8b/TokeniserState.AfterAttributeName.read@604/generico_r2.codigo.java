package org.jsoup.parser;

import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;

import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

/**
 * States and transition activations for the Tokeniser.
 */
enum TokeniserState {
    // ... (remained the same)

    AfterAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeName(t, r, this, BeforeAttributeName);
        }
    },

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeName(t, r, this, AttributeName);
        }
    },

    AfterAttributeValue_quoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAfterAttributeValue_quoted(t, r, this, BeforeAttributeName);
        }
    },

    // ... (remained the same)

    private static void readAfterAttributeName(Tokeniser t, CharacterReader r, TokeniserState elseTransition, TokeniserState transition) {
        char c = r.consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                t.transition(elseTransition);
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
            case '?': // Handle trailing ? in <?xml...?>
                if (t.tagPending instanceof Token.XmlDecl)
                    break;
                // otherwise fall through to default
            default:
                r.unconsume();
                t.error(this);
                t.transition(elseTransition);
        }
    }

    private static void readBeforeAttributeName(Tokeniser t, CharacterReader r, TokeniserState elseTransition, TokeniserState transition) {
        char c = r.consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                break;
            case '/':
                t.transition(SelfClosingStartTag);
                break;
            case '>':
                t.error(this);
                r.advance();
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
                t.transition(elseTransition);
        }
    }

    private static void readAfterAttributeValue_quoted(Tokeniser t, CharacterReader r, TokeniserState elseTransition, TokeniserState transition) {
        char c = r.consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                t.transition(elseTransition);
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
                t.transition(elseTransition);
        }
    }
}