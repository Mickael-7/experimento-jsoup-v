public class AttributeValue_unquoted {
    // ...

    public void read(Tokeniser t, CharacterReader r) {
        readAttributeValue(t, r, this, AttributeValue_unquoted);
    }
}

public class TokeniserState {
    // ...

    public abstract void read(Tokeniser t, CharacterReader r);

    private static void readAttributeValue(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
        int pos = r.pos();
        String value = r.consumeToAnySorted(attributeValueUnquoted);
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
}