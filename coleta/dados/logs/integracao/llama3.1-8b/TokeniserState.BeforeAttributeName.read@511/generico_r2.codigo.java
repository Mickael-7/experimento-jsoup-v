enum TokeniserState {
    // ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeName(t, r);
        }
    },

    AttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeName(t, r);
        }
    },

    AfterAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readWhitespaceOrClosingAngleBracket(t, r);
        }
    },

    BeforeAttributeValue {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeValue(t, r);
        }
    },

    AttributeValue_doubleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValue(t, r, true);
        }
    },

    AttributeValue_singleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValue(t, r, false);
        }
    },

    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValue(t, r, null);
        }
    },
}

private static void readAttributeName(Tokeniser t, CharacterReader r) {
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
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.tagPending.newAttribute();
            t.tagPending.appendAttributeName(replacementChar, r.pos() - 1, r.pos());
            t.transition(AttributeName);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '<':
            t.error(this);
            t.tagPending.newAttribute();
            t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
            t.transition(AttributeName);
            break;
        default: // A-Z, anything else
            t.tagPending.newAttribute();
            r.unconsume();
            t.transition(AttributeName);
    }
}

private static void readWhitespaceOrClosingAngleBracket(Tokeniser t, CharacterReader r) {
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
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeName(replacementChar, r.pos() - 1, r.pos());
            t.transition(AttributeName);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '<':
            t.error(this);
            t.tagPending.newAttribute();
            t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
            t.transition(AttributeName);
            break;
        default: // buffer underrun
            t.tagPending.newAttribute();
            r.unconsume();
            t.transition(AttributeName);
    }
}

private static void readBeforeAttributeValue(Tokeniser t, CharacterReader r) {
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

private static void readAttributeValue(Tokeniser t, CharacterReader r, Boolean quoted) {
    int pos = r.pos();
    String value = r.consumeAttributeValue(quoted);
    if (value.length() > 0)
        t.tagPending.appendAttributeValue(value, pos, r.pos());
    else
        t.tagPending.setEmptyAttributeValue();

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
            int[] ref = t.consumeCharacterReference(c, true, false);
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

private static void readWhitespaceOrClosingAngleBracket(Tokeniser t, CharacterReader r) {
    // ...
}

private static void readBeforeAttributeValue(Tokeniser t, CharacterReader r) {
    // ...
}

private static void readAttributeValue(Tokeniser t, CharacterReader r, Boolean quoted) {
    // ...
}

private static void readAttributeName(Tokeniser t, CharacterReader r) {
    // ...
}