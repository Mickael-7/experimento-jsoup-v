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
    // ... (other states remain the same)

    BeforeAttributeValue {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            while (true) {
                char c = currentReader.current();
                switch (c) {
                    case '\t':
                    case '\n':
                    case '\r':
                    case '\f':
                    case ' ':
                        currentReader.advance();
                        break;
                    case '"':
                        t.transition(AttributeValue_doubleQuoted);
                        return;
                    case '\'':
                        t.transition(AttributeValue_singleQuoted);
                        return;
                    case eof:
                        t.eofError(this);
                        if (t.syntax == xml && !t.attributeFragment)
                            t.emitTagPending();
                        else
                            t.emit(new Token.EOF());
                        t.transition(Data);
                        return;
                    case '>':
                        t.error(this);
                        currentReader.advance();
                        t.emitTagPending();
                        t.transition(Data);
                        return;
                    default:
                        t.transition(AttributeValue_unquoted);
                        return;
                }
            }
        }
    },

    AttributeValue_doubleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            while (true) {
                char c = currentReader.current();
                switch (c) {
                    case '"':
                        t.transition(AfterAttributeValue_quoted);
                        return;
                    case '&':
                        int[] ref = t.consumeCharacterReference('"', true, false);
                        if (ref != null)
                            t.tagPending.appendAttributeValue(ref, currentReader.pos(), currentReader.pos());
                        else
                            t.tagPending.appendAttributeValue('&', currentReader.pos(), currentReader.pos());
                        break;
                    case nullChar:
                        t.error(this);
                        t.tagPending.appendAttributeValue(Tokeniser.replacementChar, currentReader.pos(), currentReader.pos());
                        break;
                    case eof:
                        t.eofError(this);
                        t.transition(Data);
                        return;
                    default:
                        t.tagPending.appendAttributeValue(c, currentReader.pos(), currentReader.pos());
                }
            }
        }
    },

    AttributeValue_singleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            while (true) {
                char c = currentReader.current();
                switch (c) {
                    case '\'':
                        t.transition(AfterAttributeValue_quoted);
                        return;
                    case '&':
                        int[] ref = t.consumeCharacterReference('\'', true, false);
                        if (ref != null)
                            t.tagPending.appendAttributeValue(ref, currentReader.pos(), currentReader.pos());
                        else
                            t.tagPending.appendAttributeValue('&', currentReader.pos(), currentReader.pos());
                        break;
                    case nullChar:
                        t.error(this);
                        t.tagPending.appendAttributeValue(Tokeniser.replacementChar, currentReader.pos(), currentReader.pos());
                        break;
                    case eof:
                        t.eofError(this);
                        t.transition(Data);
                        return;
                    default:
                        t.tagPending.appendAttributeValue(c, currentReader.pos(), currentReader.pos());
                }
            }
        }
    },

    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            CharacterReader currentReader = r;
            while (true) {
                char c = currentReader.current();
                switch (c) {
                    case '\t':
                    case '\n':
                    case '\r':
                    case '\f':
                    case ' ':
                        t.transition(BeforeAttributeName);
                        return;
                    case '&':
                        int[] ref = t.consumeCharacterReference('>', true, false);
                        if (ref != null)
                            t.tagPending.appendAttributeValue(ref, currentReader.pos(), currentReader.pos());
                        else
                            t.tagPending.appendAttributeValue('&', currentReader.pos(), currentReader.pos());
                        break;
                    case '>':
                        t.emitTagPending();
                        t.transition(Data);
                        return;
                    case nullChar:
                        t.error(this);
                        t.tagPending.appendAttributeValue(Tokeniser.replacementChar, currentReader.pos(), currentReader.pos());
                        break;
                    case eof:
                        t.eofError(this);
                        t.transition(Data);
                        return;
                    case '"':
                    case '\'':
                    case '<':
                    case '=':
                    case '`':
                        t.error(this);
                        t.tagPending.appendAttributeValue(c, currentReader.pos(), currentReader.pos());
                        break;
                    default:
                        t.tagPending.appendAttributeValue(c, currentReader.pos(), currentReader.pos());
                }
            }
        }
    };

    // ... (other states remain the same)
}