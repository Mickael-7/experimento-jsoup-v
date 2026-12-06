enum TokeniserState {
    // ...

    BeforeAttributeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    t.transition(NameStartChar);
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
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(AttributeName);
                    break;
                default:
                    t.tagPending.newAttribute();
                    r.unconsume();
                    t.transition(AttributeName);
            }
        }
    },

    NameStartChar {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.consume();
            switch (c) {
                case '-':
                    t.transition(NameChar);
                    break;
                case '_':
                    t.transition(NameChar);
                    break;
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
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(AttributeName);
                    break;
                default:
                    t.tagPending.newAttribute();
                    t.transition(NameChar);
            }
        }
    },

    NameChar {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '-':
                    t.advanceTransition(NameCharDash);
                    break;
                case '_':
                    t.advanceTransition(NameCharUnderscore);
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
                case '>':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(AttributeName);
                    break;
                case '/':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(SelfClosingStartTag);
                    break;
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(BeforeAttributeValue);
                    break;
                default:
                    t.tagPending.newAttribute();
                    t.advanceTransition(NameChar);
            }
        }
    },

    NameCharDash {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '-':
                    t.advanceTransition(NameCharDashDash);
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
                case '>':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(AttributeName);
                    break;
                case '/':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(SelfClosingStartTag);
                    break;
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(BeforeAttributeValue);
                    break;
                default:
                    t.tagPending.newAttribute();
                    t.advanceTransition(NameChar);
            }
        }
    },

    NameCharUnderscore {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '_':
                    t.advanceTransition(NameCharUnderscoreUnderscore);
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
                case '>':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(AttributeName);
                    break;
                case '/':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(SelfClosingStartTag);
                    break;
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(BeforeAttributeValue);
                    break;
                default:
                    t.tagPending.newAttribute();
                    t.advanceTransition(NameChar);
            }
        }
    },

    NameCharUnderscoreUnderscore {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '_':
                    t.advanceTransition(NameCharUnderscoreUnderscoreUnderscore);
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
                case '>':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(AttributeName);
                    break;
                case '/':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(SelfClosingStartTag);
                    break;
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(BeforeAttributeValue);
                    break;
                default:
                    t.tagPending.newAttribute();
                    t.advanceTransition(NameChar);
            }
        }
    },

    NameCharUnderscoreUnderscoreUnderscore {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '_':
                    t.advanceTransition(NameCharUnderscoreUnderscoreUnderscoreUnderscore);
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
                case '>':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(AttributeName);
                    break;
                case '/':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(SelfClosingStartTag);
                    break;
                case '=':
                    t.error(this);
                    t.tagPending.newAttribute();
                    t.tagPending.appendAttributeName(c, r.pos() - 1, r.pos());
                    t.transition(BeforeAttributeValue);
                    break;
                default:
                    t.tagPending.newAttribute();
                    t.advanceTransition(NameChar);
            }
        }
    },

    // ...
}

// ...

private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    if (r.matchesAsciiAlpha()) {
        t.createTagPending(false);
        t.transition(endTagNameState);
    } else {
        t.emit("</");
        t.transition(textState);
    }
}

// ...
}

// ...

private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    if (r.matchesAsciiAlpha()) {
        String name = r.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return