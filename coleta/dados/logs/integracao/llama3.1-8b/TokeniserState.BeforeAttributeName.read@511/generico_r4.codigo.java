private static void readBeforeAttributeName(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            break; // ignore whitespace
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            r.unconsume();
            t.tagPending.newAttribute();
            t.transition(AttributeName);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '=':
            t.error(this);
            t.tagPending.newAttribute();
            t.tagPending.appendAttributeName(c, r.pos()-1, r.pos());
            t.transition(AttributeName);
            break;
        default: // A-Z, anything else
            t.tagPending.newAttribute();
            r.unconsume();
            t.transition(AttributeName);
    }
}

private static void readAttributeName(Tokeniser t, CharacterReader r) {
    int pos = r.pos();
    String name = r.consumeToAnySorted(attributeNameCharsSorted); // spec deviate - consume and emit nulls in one hit vs stepping
    t.tagPending.appendAttributeName(name, pos, r.pos());

    pos = r.pos();
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            t.transition(AfterAttributeName);
            break;
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '=':
            t.transition(BeforeAttributeValue);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        case '"':
        case '\'':
        case '<':
            t.error(this);
            t.tagPending.appendAttributeName(c, pos, r.pos());
            break;
        case '?':
            if (t.syntax == xml && t.tagPending instanceof Token.XmlDecl) {
                t.transition(AfterAttributeName);
                break;
            } // otherwise default - take it
        default: // buffer underrun
            t.tagPending.appendAttributeName(c, pos, r.pos());
    }
}

private static void readAfterAttributeName(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '\t':
        case '\n':
        case '\r':
        case '\f':
        case ' ':
            // ignore
            break;
        case '/':
            t.transition(SelfClosingStartTag);
            break;
        case '=':
            t.transition(BeforeAttributeValue);
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeName(replacementChar, r.pos()-1, r.pos());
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
            t.tagPending.appendAttributeName(c, r.pos()-1, r.pos());
            t.transition(AttributeName);
            break;
        default: // A-Z, anything else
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

private static void readAttributeValue_doubleQuoted(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '"':
            t.transition(AfterAttributeValue_quoted);
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos(), r.pos());
            break;
        case '>':
            t.error(this);
            t.emitTagPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        default:
            t.tagPending.appendAttributeValue(c, r.pos(), r.pos());
    }
}

private static void readAttributeValue_singleQuoted(Tokeniser t, CharacterReader r) {
    char c = r.consume();
    switch (c) {
        case '\'':
            t.transition(AfterAttributeValue_quoted);
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos(), r.pos());
            break;
        case '>':
            t.error(this);
            t.emitTagPending();
            t.transition(Data);
            break;
        case eof:
            t.eofError(this);
            t.transition(Data);
            break;
        default:
            t.tagPending.appendAttributeValue(c, r.pos(), r.pos());
    }
}

private static void readAttributeValue_unquoted(Tokeniser t, CharacterReader r) {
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
                t.tagPending.appendAttributeValue(ref, r.pos(), r.pos());
            else
                t.tagPending.appendAttributeValue('&', r.pos(), r.pos());
            break;
        case '>':
            t.emitTagPending();
            t.transition(Data);
            break;
        case nullChar:
            t.error(this);
            t.tagPending.appendAttributeValue(replacementChar, r.pos(), r.pos());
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
            t.tagPending.appendAttributeValue(c, r.pos(), r.pos());
            break;
        default: // hit end of buffer in first read, still in attribute
            t.tagPending.appendAttributeValue(c, r.pos(), r.pos());
    }
}

public enum TokeniserState {
    // ... same as before ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readBeforeAttributeName(t, r);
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
            readAfterAttributeName(t, r);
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
            readAttributeValue_doubleQuoted(t, r);
        }
    },
    AttributeValue_singleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValue_singleQuoted(t, r);
        }
    },
    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValue_unquoted(t, r);
        }
    },
    // ... same as before ...
}