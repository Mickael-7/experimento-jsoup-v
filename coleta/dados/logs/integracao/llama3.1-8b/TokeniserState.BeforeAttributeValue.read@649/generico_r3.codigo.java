abstract class TokeniserState {
    // ...

    private static final char nullChar = '\u0000';
    private static final char eof = CharacterReader.EOF;

    // ...

    protected abstract void read(Tokeniser t, CharacterReader r);

    private static final char replacementChar = Tokeniser.replacementChar;
    private static final String replacementStr = String.valueOf(Tokeniser.replacementChar);

    // ...

    private static final String[] attributeNameChars = new String[] {"\t", "\n", "\f", "\r", " ", "\"", "\'", "/", "<", "=", ">", "?"};
    private static final String[] attributeValueUnquoted = new String[] {"nullChar", "\t", "\n", "\f", "\r", " ", "\"", "&", "\'", "<", "=", ">", "`"};

    // ...

    protected void readData(Tokeniser t, CharacterReader r) {
        char c = r.current();
        switch (c) {
            case '&':
                t.advanceTransition(CharacterReferenceInData);
                break;
            case '<':
                t.advanceTransition(TagOpen);
                break;
            case nullChar:
                t.error(this); // NOT replacement character (oddly?)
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

    protected void readWhitespace(Tokeniser t, CharacterReader r) {
        char c = r.current();
        if (StringUtil.isWhitespace(c)) {
            t.emit(r.consumeWhitespace());
        } else {
            t.transition(Data);
        }
    }

    protected void readCharRef(Tokeniser t, CharacterReader r, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }

    protected void readRawData(Tokeniser t, CharacterReader r, TokeniserState advance) {
        char c = r.current();
        switch (c) {
            case '<':
                t.advanceTransition(advance);
                break;
            case nullChar:
                t.error(this);
                r.advance();
                t.emit(replacementChar);
                break;
            case eof:
                t.emit(new Token.EOF());
                break;
            default:
                String data = r.consumeRawData();
                t.emit(data);
                break;
        }
    }

    protected void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
        if (r.matchesAsciiAlpha()) {
            t.createTagPending(false);
            t.transition(endTagNameState);
        } else {
            t.emit("</");
            t.transition(textState);
        }
    }

    protected void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();
            t.tagPending.appendTagName(name);
            return;
        }

        if (!r.isEmpty()) {
            char c = r.current();
            if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
                r.advance();
                t.tagPending.appendTagName(c);
                return;
            }
        }

        if (t.isAppropriateEndTagToken() && !r.isEmpty()) {
            switch (r.current()) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    r.advance();
                    t.transition(BeforeAttributeName);
                    return;
                case '/':
                    r.advance();
                    t.transition(SelfClosingStartTag);
                    return;
                case '>':
                    r.advance();
                    t.emitTagPending();
                    t.transition(Data);
                    return;
            }
        }

        t.emit("</");
        t.emit(t.tagPending.name());
        t.transition(elseTransition); // reconsume the current character in the text state
    }

    protected void readAttributeValue(Tokeniser t, CharacterReader r) {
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

    protected void readAttributeValueDoubleQuoted(Tokeniser t, CharacterReader r) {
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

    protected void readAttributeValueSingleQuoted(Tokeniser t, CharacterReader r) {
        int pos = r.pos();
        String value = r.consumeAttributeQuoted(true);
        if (value.length() > 0)
            t.tagPending.appendAttributeValue(value, pos, r.pos());
        else
            t.tagPending.setEmptyAttributeValue();

        pos = r.pos();
        char c = r.consume();
        switch (c) {
            case '\'':
                t.transition(AfterAttributeValue_quoted);
                break;
            case '&':
                int[] ref = t.consumeCharacterReference('\'', true, false);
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

    protected void readAttributeValueUnquoted(Tokeniser t, CharacterReader r) {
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

    protected void readAttributeName(Tokeniser t, CharacterReader r) {
        int pos = r.pos();
        String name = r.consumeToAnySorted(attributeNameChars);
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
                t.tagPending.appendAttributeName(c, pos,