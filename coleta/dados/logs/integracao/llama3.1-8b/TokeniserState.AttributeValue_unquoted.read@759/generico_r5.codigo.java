// Refatorado: movei as lógicas comuns para estados de TokeniserState em métodos auxiliares
enum TokeniserState {
    // ...

    Data {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCommon(r, t);
        }
    },
    Rcdata { 
        @Override void read(Tokeniser t, CharacterReader r) {
            readCommon(r, t);
        }
    },
    // ...

    private static void readCommon(CharacterReader r, Tokeniser t) {
        switch (r.current()) {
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
}

// Refatorado: movei as lógicas comuns para estados de TokeniserState em métodos auxiliares
enum TokeniserState {
    // ...

    DataWhitespace {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readWhitespace(r, t);
        }
    },
    // ...

    private static void readWhitespace(CharacterReader r, Tokeniser t) {
        char c = r.current();
        if (StringUtil.isWhitespace(c)) {
            t.emit(r.consumeWhitespace());
        } else if (c == '&' && t.isWhitespaceReference()) {
            // whitespace references eg &#32; will extend this run; others will unread until after the whitespace token
            r.advance();
            int[] ref = t.consumeCharacterReference(null, false, false);
            assert ref != null;
            t.emit(ref);
        } else {
            t.transition(Data);
            // splitting before a null could leave a stray space before a later frameset
            if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
        }
    }
}

// Refatorado: movei as lógicas comuns para estados de TokeniserState em métodos auxiliares
enum TokeniserState {
    // ...

    Rawtext {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(r, t, this, RawtextLessthanSign);
        }
    },
    ScriptData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readRawData(r, t, this, ScriptDataLessthanSign);
        }
    },
    // ...

    private static void readRawData(CharacterReader r, Tokeniser t, TokeniserState current, TokeniserState advance) {
        switch (r.current()) {
            case '<':
                t.advanceTransition(advance);
                break;
            case nullChar:
                t.error(current);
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
}

// Refatorado: movei as lógicas comuns para estados de TokeniserState em métodos auxiliares
enum TokeniserState {
    // ...

    CharacterReferenceInData {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },
    CharacterReferenceInRcdata {
        @Override void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Rcdata);
        }
    },
    // ...

    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }
}

// Refatorado: movei as lógicas comuns para estados de TokeniserState em métodos auxiliares
enum TokeniserState {
    // ...

    TagOpen {
        // from < in data
        @Override void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case '!':
                    t.advanceTransition(MarkupDeclarationOpen);
                    break;
                case '/':
                    t.advanceTransition(EndTagOpen);
                    break;
                case '?':
                    t.advanceTransition(ProcessingInstructionOpen);
                    break;
                default:
                    if (r.matchesAsciiAlpha()) {
                        t.createTagPending(true);
                        t.transition(TagName);
                    } else {
                        t.error(this);
                        t.emit('<'); // char that got us here
                        t.transition(Data);
                    }
                    break;
            }
        }
    },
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

    private static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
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

    private static boolean isCustomEndTagNameChar(char c) {
        return c != '<' && c != '/' && c != '>' && !StringUtil.isWhitespace(c);
    }
}

private static void readTagName(Tokeniser t, CharacterReader r) {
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