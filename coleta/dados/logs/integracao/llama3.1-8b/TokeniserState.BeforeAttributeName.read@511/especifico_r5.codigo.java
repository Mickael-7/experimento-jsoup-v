// ...

enum TokeniserState {
    // ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            beforeAttributeName(t, r);
        }
    };

    // ...

    private void beforeAttributeName(Tokeniser t, CharacterReader r) {
        char c = r.current();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                ignoreWhitespace(t, r);
                break;
            case '/':
                t.transition(SelfClosingStartTag);
                break;
            case '>':
                t.emitTagPending();
                t.transition(Data);
                break;
            case nullChar:
                r.unconsume();
                t.error(this);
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

    private void ignoreWhitespace(Tokeniser t, CharacterReader r) {
        r.advance();
    }

    // ...

    AttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            attributeName(t, r);
        }
    };

    private void attributeName(Tokeniser t, CharacterReader r) {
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
                t.transition(BeforeAttributeName);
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

    // ...

    BeforeAttributeValue {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            beforeAttributeValue(t, r);
        }
    };

    private void beforeAttributeValue(Tokeniser t, CharacterReader r) {
        char c = r.current();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                r.advance();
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

    // ...

    AttributeValue_doubleQuoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            attributeValueDoubleQuoted(t, r);
        }
    };

    private void attributeValueDoubleQuoted(Tokeniser t, CharacterReader r) {
        int pos = r.pos();
        String value = r.consumeAttributeQuoted(false);
        if (value.length() > 0)
            t.tagPending.appendAttributeValue(value, pos, r.pos());
        else
            t.tagPending.setEmptyAttributeValue();

        pos = r.pos();
        char c = r.consume();
        switch (c) {
            case '"':
                t.transition(AfterAttributeValue_quoted);
                break;
            case '&':
                int[] ref = t.consumeCharacterReference('"', true, false);
                if (ref != null)
                    t.tagPending.appendAttributeValue(ref, pos, r.pos());
                else
                    t.tagPending.appendAttributeValue('&', pos, r.pos());
                break;
            case nullChar:
                t.error(this);
                t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
                break;
            case eof:
                t.eofError(this);
                t.transition(Data);
                break;
            default: // hit end of buffer in first read, still in attribute
                t.tagPending.appendAttributeValue(c, pos, r.pos());
        }
    }

    // ...

    AfterAttributeValue_quoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            afterAttributeValueQuoted(t, r);
        }
    };

    private void afterAttributeValueQuoted(Tokeniser t, CharacterReader r) {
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
            case '?': // Handle trailing ? in <?xml...?>
                if (t.tagPending instanceof Token.XmlDecl)
                    break;
                // otherwise fall through to default
            default:
                r.unconsume();
                t.error(this);
                t.transition(BeforeAttributeName);
        }
    }

    // ...

    BogusComment {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            bogusComment(t, r);
        }
    };

    private void bogusComment(Tokeniser t, CharacterReader r) {
        // todo: handle bogus comment starting from eof. when does that trigger?
        t.commentPending.append(r.consumeToAny('>', nullChar));
        if (r.current() == nullChar) {
            t.error(this);
            r.advance();
            t.commentPending.append(replacementChar);
            return;
        }
        char next = r.current();
        if (next == '>' || next == eof) {
            r.consume();
            t.emitCommentPending();
            t.transition(Data);
        }
    }

    // ...
}