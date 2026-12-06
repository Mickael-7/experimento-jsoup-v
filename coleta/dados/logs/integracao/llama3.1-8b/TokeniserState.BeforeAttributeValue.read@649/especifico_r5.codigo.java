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
    // ... (rest of the states remain the same)

    BeforeAttributeValue {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    r.advance();
                    // ignore
                    break;
                case '"':
                    r.advance();
                    t.transition(AttributeValue_doubleQuoted);
                    break;
                case '\'':
                    r.advance();
                    t.transition(AttributeValue_singleQuoted);
                    break;
                case eof:
                    t.eofError(this);
                    // follow html spec at eof and drop; but in xml we keep:
                    if (t.syntax == xml && !t.attributeFragment)
                        t.emitTagPending();
                    else
                        t.emit(new Token.EOF());
                    t.transition(Data);
                    break;
                case '>':
                    t.error(this);
                    r.advance();
                    t.emitTagPending();
                    t.transition(Data);
                    break;
                default:
                    t.transition(AttributeValue_unquoted);
            }
        }
    },

    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            int pos = r.pos();
            String value = r.consumeToAnySorted(attributeValueUnquoted);
            if (value.length() > 0)
                t.tagPending.appendAttributeValue(value, pos, r.pos());

            pos = r.pos();
            char c = r.consume();
            switch (c) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    t.transition(BeforeAttributeName);
                    break;
                case '&':
                    int[] ref = t.consumeCharacterReference('>', true, false);
                    if (ref != null)
                        t.tagPending.appendAttributeValue(ref, pos, r.pos());
                    else
                        t.tagPending.appendAttributeValue('&', pos, r.pos());
                    break;
                case '>':
                    t.emitTagPending();
                    t.transition(Data);
                    break;
                case nullChar:
                    t.error(this);
                    t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
                    break;
                case eof:
                    t.eofError(this);
                    t.transition(Data);
                    break;
                case '"':
                case '\'':
                case '<':
                case '=':
                case '`':
                    t.error(this);
                    t.tagPending.appendAttributeValue(c, pos, r.pos());
                    break;
                default: // hit end of buffer in first read, still in attribute
                    t.tagPending.appendAttributeValue(c, pos, r.pos());
            }
        }
    },

    // ... (rest of the states remain the same)
}

class Tokeniser {
    // ... (rest of the class remains the same)

    private void readCharRef(TokeniserState state, int[] ref) {
        if (ref == null)
            emit('&');
        else
            emit(ref);
        transition(state);
    }

    private void readAttributeValue_unquoted(TokeniserState state) {
        int pos = pos();
        String value = consumeToAnySorted(attributeValueUnquoted);
        if (value.length() > 0)
            tagPending.appendAttributeValue(value, pos, pos());

        pos = pos();
        char c = consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                transition(BeforeAttributeName);
                break;
            case '&':
                int[] ref = consumeCharacterReference('>', true, false);
                if (ref != null)
                    tagPending.appendAttributeValue(ref, pos, pos());
                else
                    tagPending.appendAttributeValue('&', pos, pos());
                break;
            case '>':
                emitTagPending();
                transition(Data);
                break;
            case nullChar:
                error(this);
                tagPending.appendAttributeValue(replacementChar, pos, pos());
                break;
            case eof:
                eofError(this);
                transition(Data);
                break;
            case '"':
            case '\'':
            case '<':
            case '=':
            case '`':
                error(this);
                tagPending.appendAttributeValue(c, pos, pos());
                break;
            default: // hit end of buffer in first read, still in attribute
                tagPending.appendAttributeValue(c, pos, pos());
        }
    }

    private void readAttributeValue_quoted(TokeniserState state) {
        int pos = pos();
        String value = consumeAttributeQuoted(false);
        if (value.length() > 0)
            tagPending.appendAttributeValue(value, pos, pos());

        pos = pos();
        char c = consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                transition(AfterAttributeValue_quoted);
                break;
            case '&':
                int[] ref = consumeCharacterReference('>', true, false);
                if (ref != null)
                    tagPending.appendAttributeValue(ref, pos, pos());
                else
                    tagPending.appendAttributeValue('&', pos, pos());
                break;
            case nullChar:
                error(this);
                tagPending.appendAttributeValue(replacementChar, pos, pos());
                break;
            case eof:
                eofError(this);
                transition(Data);
                break;
            default: // hit end of buffer in first read, still in attribute
                tagPending.appendAttributeValue(c, pos, pos());
        }
    }

    private void readAttributeValue_singleQuoted(TokeniserState state) {
        int pos = pos();
        String value = consumeAttributeQuoted(true);
        if (value.length() > 0)
            tagPending.appendAttributeValue(value, pos, pos());

        pos = pos();
        char c = consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                transition(AfterAttributeValue_quoted);
                break;
            case '&':
                int[] ref = consumeCharacterReference('>', true, false);
                if (ref != null)
                    tagPending.appendAttributeValue(ref, pos, pos());
                else
                    tagPending.appendAttributeValue('&', pos, pos());
                break;
            case nullChar:
                error(this);
                tagPending.appendAttributeValue(replacementChar, pos, pos());
                break;
            case eof:
                eofError(this);
                transition(Data);
                break;
            default: // hit end of buffer in first read, still in attribute
                tagPending.appendAttributeValue(c, pos, pos());
        }
    }

    private void readAttributeValue_doubleQuoted(TokeniserState state) {
        int pos = pos();
        String value = consumeAttributeQuoted(false);
        if (value.length() > 0)
            tagPending.appendAttributeValue(value, pos, pos());

        pos = pos();
        char c = consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                transition(AfterAttributeValue_quoted);
                break;
            case '&':
                int[] ref = consumeCharacterReference('>', true, false);
                if (ref != null)
                    tagPending.appendAttributeValue(ref, pos, pos());
                else
                    tagPending.appendAttributeValue('&', pos, pos());
                break;
            case nullChar:
                error(this);
                tagPending.appendAttributeValue(replacementChar, pos, pos());
                break;
            case eof:
                eofError(this);
                transition(Data);
                break;
            default: // hit end of buffer in first read, still in attribute
                tagPending.appendAttributeValue(c, pos, pos());
        }
    }
}

class CharacterReader {
    // ... (rest of the class remains the same)

    private String consumeToAnySorted(char[] chars) {
        int pos = pos();
        while (true) {
            char c = current();
            if (chars.indexOf(c) != -1) {
                advance();
                return substring(pos, pos());
            } else if (isEmpty()) {
                eof = true;
                return substring(pos);
            } else {
                advance();
            }
        }
    }

    private String consumeToAny(char c1, char c2) {
        int pos = pos();
        while (true) {
            char c = current();
            if (c == c1 || c == c2) {
                advance();
                return substring(pos, pos());
            } else if (isEmpty()) {
                eof = true;
                return substring(pos);
            } else {
                advance();
            }
        }
    }

    private String consumeAttributeQuoted(boolean singleQuoted) {
        int pos = pos();
        while (true) {
            char c = current();
            if (singleQuoted && c == '\'') {
                advance();
                return substring(pos, pos());
            } else if (!singleQuoted && c == '"') {
                advance();
                return substring(pos, pos());
            } else if (isEmpty()) {
                eof = true;
                return substring(pos);
            } else {
                advance();
            }
        }
    }

    private String consumeData() {
        int pos = pos();
        while (true) {
            char c = current();
            if (c == '&' || c == '<') {
                advance();
                return substring(pos, pos());
            } else if (isEmpty()) {
                eof = true;
                return substring(pos);
            } else {
                advance();
            }
        }
    }

    private String consumeDataWhitespace() {
        int pos = pos();
        while (true) {