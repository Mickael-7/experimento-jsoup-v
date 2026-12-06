enum TokeniserState {
    // ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            if (c == nullChar) {
                r.advance();
                t.error(this);
                t.tagPending.newAttribute();
                t.transition(AttributeName);
                return;
            }
            if (c == '"' || c == '\'' || c == '=' || c == '?') {
                r.unconsume();
                t.error(this);
                t.tagPending.newAttribute();
                t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                t.transition(AttributeName);
                return;
            }
            t.tagPending.newAttribute();
            r.unconsume();
            t.transition(AttributeName);
        }
    },

    AttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            int pos = r.pos();
            String name = r.consumeToAnySorted(attributeNameCharsSorted);
            t.tagPending.appendAttributeName(name, pos, r.pos());

            char c = r.current();
            if (c == nullChar) {
                t.error(this);
                t.tagPending.appendAttributeName(replacementChar, pos, r.pos());
                t.transition(AfterAttributeName);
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
            if (c == '>') {
                t.error(this);
                r.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
            }
            t.transition(BeforeAttributeName);
        }
    },

    AfterAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            if (c == nullChar) {
                t.error(this);
                t.tagPending.appendAttributeName(replacementChar, r.pos() - 1, r.pos());
                t.transition(BeforeAttributeName);
                return;
            }
            if (c == '"') {
                t.error(this);
                t.tagPending.newAttribute();
                t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                t.transition(AttributeName);
                return;
            }
            if (c == '\'') {
                t.error(this);
                t.tagPending.newAttribute();
                t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                t.transition(AttributeName);
                return;
            }
            if (c == '>') {
                t.error(this);
                r.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
            }
            t.transition(BeforeAttributeName);
        }
    },

    // ...
}

private static boolean isTagNameChar(char c) {
    return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_' || c == ':';
}

private static boolean isAttributeValueChar(char c) {
    return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' || c == '_' || c == ':' || c == '.';
}

private static boolean isEndTagChar(char c) {
    return c == '/' || c == '>' || c == ':' || c == '.';
}

private static void readAttributeName(Tokeniser t, CharacterReader r, TokeniserState transition) {
    int pos = r.pos();
    String name = r.consumeToAnySorted(attributeNameCharsSorted);
    t.tagPending.appendAttributeName(name, pos, r.pos());
    t.transition(transition);
}

private static void readAttributeValue(Tokeniser t, CharacterReader r, TokeniserState transition) {
    int pos = r.pos();
    String value = r.consumeToAnySorted(attributeValueUnquoted);
    t.tagPending.appendAttributeValue(value, pos, r.pos());
    t.transition(transition);
}

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState transition) {
    char c = r.current();
    if (c == nullChar) {
        t.error(this);
        r.advance();
        return;
    }
    if (c == '>') {
        r.advance();
        t.emitTagPending();
        t.transition(transition);
        return;
    }
    t.transition(transition);
}

enum TokeniserState {
    // ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            if (c == nullChar) {
                r.advance();
                t.error(this);
                t.tagPending.newAttribute();
                t.transition(AttributeName);
                return;
            }
            if (c == '"' || c == '\'' || c == '=' || c == '?') {
                r.unconsume();
                t.error(this);
                t.tagPending.newAttribute();
                t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                t.transition(AttributeName);
                return;
            }
            t.tagPending.newAttribute();
            r.unconsume();
            t.transition(AttributeName);
        }
    },

    AttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            if (c == nullChar) {
                t.error(this);
                t.tagPending.appendAttributeName(replacementChar, r.pos() - 1, r.pos());
                t.transition(AfterAttributeName);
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
            if (c == '>') {
                t.error(this);
                r.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
            }
            readAttributeName(t, r, BeforeAttributeName);
        }
    },

    AfterAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            if (c == nullChar) {
                t.error(this);
                t.tagPending.appendAttributeName(replacementChar, r.pos() - 1, r.pos());
                t.transition(BeforeAttributeName);
                return;
            }
            if (c == '"') {
                t.error(this);
                t.tagPending.newAttribute();
                t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                t.transition(AttributeName);
                return;
            }
            if (c == '\'') {
                t.error(this);
                t.tagPending.newAttribute();
                t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                t.transition(AttributeName);
                return;
            }
            if (c == '>') {
                t.error(this);
                r.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
            }
            t.transition(BeforeAttributeName);
        }
    },

    // ...
}