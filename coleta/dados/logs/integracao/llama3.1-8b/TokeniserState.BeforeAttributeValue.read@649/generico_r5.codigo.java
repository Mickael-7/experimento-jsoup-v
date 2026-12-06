private static void readBeforeAttributeValue(Tokeniser t, CharacterReader r) {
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

private static void readAttributeValueQuoted(Tokeniser t, CharacterReader r, boolean singleQuoted) {
    int pos = r.pos();
    String value = r.consumeAttributeQuoted(singleQuoted);
    if (value.length() > 0)
        t.tagPending.appendAttributeValue(value, pos, r.pos());
    else
        t.tagPending.setEmptyAttributeValue();

    pos = r.pos();
    char c = r.consume();
    switch (c) {
        case singleQuoted ? '\'' : '"':
            t.transition(AfterAttributeValue_quoted);
            break;
        case '&':
            int[] ref = t.consumeCharacterReference(singleQuoted ? '\'' : '"', true, false);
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
        default:
            t.tagPending.appendAttributeValue(c, pos, r.pos());
    }
}

private static void readAttributeValueUnquoted(Tokeniser t, CharacterReader r) {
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
        default:
            t.tagPending.appendAttributeValue(c, pos, r.pos());
    }
}

private static void readAfterAttributeValueQuoted(Tokeniser t, CharacterReader r) {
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

BeforeAttributeValue {
    @Override
    void read(Tokeniser t, CharacterReader r) {
        readBeforeAttributeValue(t, r);
    }
}