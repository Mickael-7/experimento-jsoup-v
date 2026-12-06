public enum TokeniserState {
    // ...

    Data {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            consumeData(t, r);
            t.emit(r.consumeData());
        }
    },

    DataWhitespace {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            if (StringUtil.isWhitespace(r.current())) {
                t.emit(r.consumeWhitespace());
            } else if (t.isWhitespaceReference()) {
                r.advance();
                t.consumeCharacterReference(null, false, false);
            } else {
                t.transition(Data);
            }
        }
    },

    // ...

    private void consumeData(Tokeniser t, CharacterReader r) {
        switch (r.current()) {
            case '&':
                t.advanceTransition(CharacterReferenceInData);
                break;
            case '<':
                t.advanceTransition(TagOpen);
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
                String data = r.consumeData();
                t.emit(data);
                break;
        }
    }

    private void readCharRef(Tokeniser t, CharacterReader r) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(CharacterReferenceInData);
    }

    private void readDataWhitespace(Tokeniser t, CharacterReader r) {
        if (StringUtil.isWhitespace(r.current())) {
            t.emit(r.consumeWhitespace());
        } else if (t.isWhitespaceReference()) {
            r.advance();
            t.consumeCharacterReference(null, false, false);
        } else {
            t.transition(Data);
        }
    }

    private void readTagOpen(Tokeniser t, CharacterReader r) {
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
                    t.emit('<'); // char que nos levou aqui
                    t.transition(Data);
                }
                break;
        }
    }

    private void readEndTagOpen(Tokeniser t, CharacterReader r) {
        if (r.isEmpty()) {
            t.eofError(this);
            t.emit("</");
            t.transition(Data);
        } else if (r.matchesAsciiAlpha()) {
            t.createTagPending(false);
            t.transition(TagName);
        } else if (r.matches('>')) {
            t.error(this);
            t.advanceTransition(Data);
        } else {
            t.error(this);
            t.createBogusCommentPending();
            t.transition(BogusComment);
        }
    }

    private void readTagname(Tokeniser t, CharacterReader r) {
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
            case nullChar: // caractere de substituição
                t.tagPending.appendTagName(replacementStr);
                break;
            case eof: // deve emitir o tag pendente?
                t.eofError(this);
                t.transition(Data);
                break;
            default: // buffer underrun
                t.tagPending.appendTagName(c);
        }
    }

    // ...

    private void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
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

    private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
        byte context = None;
        TokenData subset = t.doctypePending.internalSubset;

        while (true) {
            char c = r.consume();
            switch (c) {
                case '\'':
                    subset.append(c);
                    if (context == None) context = SingleQuote;
                    else if (context == SingleQuote) context = None;
                    break;
                case '"':
                    subset.append(c);
                    if (context == None) context = DoubleQuote;
                    else if (context == DoubleQuote) context = None;
                    break;
                case '<':
                    subset.append(c);
                    if (context == None) {
                        if (r.matchConsume("!--")) {
                            subset.append("!--");
                            context = Comment;
                        } else if (r.matchConsume("?")) {
                            subset.append('?');
                            context = ProcessingInstruction;
                        }
                    }
                    break;
                case '-':
                    subset.append(c);
                    if (context == Comment && r.matchConsume("->")) {
                        subset.append("->");
                        context = None;
                    }
                    break;
                case '?':
                    subset.append(c);
                    if (context == ProcessingInstruction && r.matches('>')) {
                        r.advance();
                        subset.append('>');
                        context = None;
                    }
                    break;
                case ']':
                    if (context == None) {
                        String ws = r.consumeMatching(StringUtil::isWhitespace);
                        if (r.matches('>')) {
                            r.advance();
                            t.emitDoctypePending();
                            t.transition(Data);
                            return;
                        }
                        subset.append(c);
                        subset.append(ws);
                        break;
                    }
                    subset.append(c);
                    break;
                case nullChar:
                    t.error(current);
                    subset.append(replacementChar);
                    break;
                case eof:
                    t.eofError(current);
                    t.emitDoctypePending();
                    t.transition(Data);
                    return;
                default:
                    subset.append(c);
                    break;
            }
        }
    }
}

private void consumeData(Tokeniser t, CharacterReader r) {
    // ...
}

private void readCharRef(Tokeniser t, CharacterReader r) {
    // ...
}

private void readDataWhitespace(Tokeniser t, CharacterReader r) {
    // ...
}

private void readTagOpen(Tokeniser t, CharacterReader r) {
    // ...
}

private void readEndTagOpen(Tokeniser t, CharacterReader r) {
    // ...
}

private void readTagname(Tokeniser t, CharacterReader r) {
    // ...
}

private void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    // ...
}

private void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    // ...
}

public enum TokeniserState {
    // ...

    Data {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            consumeData(t, r);
        }
    },

    DataWhitespace {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDataWhitespace(t, r);
        }
    },

    // ...

    private void consumeData(Tokeniser t, CharacterReader r) {
        switch (r.current()) {
            case '&':
                t.advanceTransition(CharacterReferenceInData);
                break;
            case '<':
                t.advanceTransition(TagOpen);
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
                String data = r.consumeData();
                t.emit(data);
                break;
        }
    }

    private void readDataWhitespace(Tokeniser t, CharacterReader r) {
        if (StringUtil.isWhitespace(r.current())) {
            t.emit(r.consumeWhitespace());
        } else if (t.isWhitespaceReference()) {
            r.advance();
            t.consumeCharacterReference(null, false, false);
        } else {
            t.transition(Data);
        }
    }

    // ...
}

public enum TokeniserState {
    // ...

    CharacterReferenceInData {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, r);
        }
    },

    Rawtext {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, RawtextLessthanSign);
        }
    },

    DoctypeInternalSubset {
        @Override
        void read(Tokeniser t, CharacterReader r, TokeniserState current) {
            readDoctypeInternalSubset(t, r, current);
        }
    },