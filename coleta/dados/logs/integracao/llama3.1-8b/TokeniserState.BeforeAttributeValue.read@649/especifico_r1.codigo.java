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

    BeforeAttributeValue {
        @Override void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
                r.advance();
                return;
            }
            if (c == '"') {
                t.transition(AttributeValue_doubleQuoted);
                return;
            }
            if (c == '\'') {
                t.transition(AttributeValue_singleQuoted);
                return;
            }
            if (c == eof) {
                t.eofError(this);
                if (t.syntax == xml && !t.attributeFragment) {
                    t.emitTagPending();
                } else {
                    t.emit(new Token.EOF());
                }
                t.transition(Data);
                return;
            }
            t.transition(AttributeValue_unquoted);
        }
    },
    AttributeValue_doubleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            int pos = r.pos();
            String value = r.consumeAttributeQuoted(false);
            if (value.length() > 0) {
                t.tagPending.appendAttributeValue(value, pos, r.pos());
            } else {
                t.tagPending.setEmptyAttributeValue();
            }
            pos = r.pos();
            char c = r.consume();
            if (c == '"') {
                t.transition(AfterAttributeValue_quoted);
                return;
            }
            if (c == '&') {
                int[] ref = t.consumeCharacterReference('"', true, false);
                if (ref != null) {
                    t.tagPending.appendAttributeValue(ref, pos, r.pos());
                } else {
                    t.tagPending.appendAttributeValue('&', pos, r.pos());
                }
                return;
            }
            if (c == nullChar) {
                t.error(this);
                t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
                return;
            }
            if (c == eof) {
                t.eofError(this);
                t.transition(Data);
                return;
            }
            t.tagPending.appendAttributeValue(c, pos, r.pos());
        }
    },
    AttributeValue_singleQuoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            int pos = r.pos();
            String value = r.consumeAttributeQuoted(true);
            if (value.length() > 0) {
                t.tagPending.appendAttributeValue(value, pos, r.pos());
            } else {
                t.tagPending.setEmptyAttributeValue();
            }
            pos = r.pos();
            char c = r.consume();
            if (c == '\'') {
                t.transition(AfterAttributeValue_quoted);
                return;
            }
            if (c == '&') {
                int[] ref = t.consumeCharacterReference('\'', true, false);
                if (ref != null) {
                    t.tagPending.appendAttributeValue(ref, pos, r.pos());
                } else {
                    t.tagPending.appendAttributeValue('&', pos, r.pos());
                }
                return;
            }
            if (c == nullChar) {
                t.error(this);
                t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
                return;
            }
            if (c == eof) {
                t.eofError(this);
                t.transition(Data);
                return;
            }
            t.tagPending.appendAttributeValue(c, pos, r.pos());
        }
    },
    AttributeValue_unquoted {
        @Override void read(Tokeniser t, CharacterReader r) {
            int pos = r.pos();
            String value = r.consumeToAnySorted(attributeValueUnquoted);
            if (value.length() > 0) {
                t.tagPending.appendAttributeValue(value, pos, r.pos());
            }
            pos = r.pos();
            char c = r.consume();
            if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
                t.transition(BeforeAttributeName);
                return;
            }
            if (c == '&') {
                int[] ref = t.consumeCharacterReference('>', true, false);
                if (ref != null) {
                    t.tagPending.appendAttributeValue(ref, pos, r.pos());
                } else {
                    t.tagPending.appendAttributeValue('&', pos, r.pos());
                }
                return;
            }
            if (c == '>') {
                t.emitTagPending();
                t.transition(Data);
                return;
            }
            if (c == nullChar) {
                t.error(this);
                t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
                return;
            }
            if (c == eof) {
                t.eofError(this);
                t.transition(Data);
                return;
            }
            if (c == '"') {
                t.error(this);
                t.tagPending.appendAttributeValue(c, pos, r.pos());
                return;
            }
            if (c == '\'') {
                t.error(this);
                t.tagPending.appendAttributeValue(c, pos, r.pos());
                return;
            }
            if (c == '<') {
                t.error(this);
                t.tagPending.appendAttributeValue(c, pos, r.pos());
                return;
            }
            if (c == '=') {
                t.error(this);
                t.tagPending.appendAttributeValue(c, pos, r.pos());
                return;
            }
            if (c == '`') {
                t.error(this);
                t.tagPending.appendAttributeValue(c, pos, r.pos());
                return;
            }
            t.tagPending.appendAttributeValue(c, pos, r.pos());
        }
    },
    // ... (rest of the enum remains the same)

    // New private methods
    private static void readAttributeValue_unquoted(Tokeniser t, CharacterReader r) {
        int pos = r.pos();
        String value = r.consumeToAnySorted(attributeValueUnquoted);
        if (value.length() > 0) {
            t.tagPending.appendAttributeValue(value, pos, r.pos());
        }
        pos = r.pos();
        char c = r.consume();
        if (c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ') {
            t.transition(BeforeAttributeName);
            return;
        }
        if (c == '&') {
            int[] ref = t.consumeCharacterReference('>', true, false);
            if (ref != null) {
                t.tagPending.appendAttributeValue(ref, pos, r.pos());
            } else {
                t.tagPending.appendAttributeValue('&', pos, r.pos());
            }
            return;
        }
        if (c == '>') {
            t.emitTagPending();
            t.transition(Data);
            return;
        }
        if (c == nullChar) {
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
            return;
        }
        if (c == eof) {
            t.eofError(this);
            t.transition(Data);
            return;
        }
        if (c == '"') {
            t.error(this);
            t.tagPending.appendAttributeValue(c, pos, r.pos());
            return;
        }
        if (c == '\'') {
            t.error(this);
            t.tagPending.appendAttributeValue(c, pos, r.pos());
            return;
        }
        if (c == '<') {
            t.error(this);
            t.tagPending.appendAttributeValue(c, pos, r.pos());
            return;
        }
        if (c == '=') {
            t.error(this);
            t.tagPending.appendAttributeValue(c, pos, r.pos());
            return;
        }
        if (c == '`') {
            t.error(this);
            t.tagPending.appendAttributeValue(c, pos, r.pos());
            return;
        }
        t.tagPending.appendAttributeValue(c, pos, r.pos());
    }

    private static void readAttributeValue_quoted(Tokeniser t, CharacterReader r, boolean quoted) {
        int pos = r.pos();
        String value = r.consumeAttributeQuoted(quoted);
        if (value.length() > 0) {
            t.tagPending.appendAttributeValue(value, pos, r.pos());
        } else {
            t.tagPending.setEmptyAttributeValue();
        }
        pos = r.pos();
        char c = r.consume();
        if (c == (quoted ? (quoted ? '\'' : '"') : '\t' || c == '\n' || c == '\r' || c == '\f' || c == ' ')) {
            t.transition(AfterAttributeValue_quoted);
            return;
        }
        if (c == '&') {
            int[] ref = t.consumeCharacterReference(quoted ? (quoted ? '\'' : '"') : '>', true, false);
            if (ref != null) {
                t.tagPending.appendAttributeValue(ref, pos, r.pos());
            } else {
                t.tagPending.appendAttributeValue('&', pos, r.pos());
            }
            return;
        }
        if (c == nullChar) {
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
            return;
        }
        if (c == eof) {
            t.eofError(this);
            t.transition(Data);
            return;
        }
        t.tagPending.appendAttributeValue(c, pos, r.pos());
    }
}