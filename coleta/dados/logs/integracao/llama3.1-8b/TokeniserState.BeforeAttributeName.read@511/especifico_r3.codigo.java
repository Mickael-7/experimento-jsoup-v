enum TokeniserState {
    // ...

    Data {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case '&':
                    processCharacterReference(t, r);
                    break;
                case '<':
                    t.advanceTransition(TagOpen);
                    break;
                case nullChar:
                    t.error(this);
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
        }
    },

    // ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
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
                case '?': // Handle trailing ? in <?xml...?>
                    if (t.tagPending instanceof Token.XmlDecl)
                        break;
                    // otherwise fall through to default
                default: // A-Z, anything else
                    t.tagPending.newAttribute();
                    r.unconsume();
                    t.transition(AttributeName);
            }
        }
    },

    // ...

    BeforeDoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            if (r.matchesAsciiAlpha()) {
                t.createDoctypePending();
                t.transition(DoctypeName);
                return;
            }
            char c = r.current();
            switch (c) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    r.advance();
                    break; // ignore whitespace
                case nullChar:
                    t.error(this);
                    t.createDoctypePending();
                    t.doctypePending.name.append(replacementChar);
                    t.advanceTransition(DoctypeName);
                    break;
                case '>':
                    t.error(this);
                    t.createDoctypePending();
                    t.doctypePending.forceQuirks = true;
                    r.advance();
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                case eof:
                    t.eofError(this);
                    t.createDoctypePending();
                    t.doctypePending.forceQuirks = true;
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                default:
                    t.createDoctypePending();
                    t.doctypePending.name.append(c);
                    t.advanceTransition(DoctypeName);
            }
        }
    },

    // ...

    private void processCharacterReference(Tokeniser t, CharacterReader r) {
        int[] ref = t.consumeCharacterReference('&', true, false);
        if (ref != null)
            t.emit(ref);
        else
            t.emit('&');
    }

    private void processTagName(Tokeniser t, CharacterReader r) {
        String tagName = r.consumeTagName();
        t.tagPending.appendTagName(tagName);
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
            case nullChar: // replacement
                t.tagPending.appendTagName(replacementStr);
                break;
            case eof: // should emit pending tag?
                t.eofError(this);
                t.transition(Data);
                break;
            default: // buffer underrun
                t.tagPending.appendTagName(c);
        }
    }

    private void processAttributeName(Tokeniser t, CharacterReader r) {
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

    private void processAttributeValue(Tokeniser t, CharacterReader r, boolean quoted) {
        int pos = r.pos();
        String value = r.consumeAttributeQuoted(quoted);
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
                int[] ref = t.consumeCharacterReference('>', quoted, false);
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
}

private void processCharacterReference(Tokeniser t, CharacterReader r) {
    int[] ref = t.consumeCharacterReference('&', true, false);
    if (ref != null)
        t.emit(ref);
    else
        t.emit('&');
}

private void processTagName(Tokeniser t, CharacterReader r) {
    String tagName = r.consumeTagName();
    t.tagPending.appendTagName(tagName);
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
        case nullChar: // replacement
            t.tagPending.appendTagName(replacementStr);
            break;
        case eof: // should emit pending tag?
            t.eofError(this);
            t.transition(Data);
            break;
        default: // buffer underrun
            t.tagPending.appendTagName(c);
    }
}

private void processAttributeName(Tokeniser t, CharacterReader r) {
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

private void processAttributeValue(Tokeniser t, CharacterReader r