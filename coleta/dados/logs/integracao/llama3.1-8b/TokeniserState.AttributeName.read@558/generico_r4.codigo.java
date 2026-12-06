// Estado de dados em branco
enum TokeniserState {
    // ...

    private static final char nullChar = '\u0000';
    private static final char eof = CharacterReader.EOF;

    // ...

    // Estado de dados em branco
    DataWhitespace {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            if (StringUtil.isWhitespace(c)) {
                t.emit(r.consumeWhitespace());
            } else {
                handleDataWhitespaceReference(t, r);
            }
        }
    }

    // Estado de dados em branco com caracteres de referência de espaço em branco
    private static void handleDataWhitespaceReference(Tokeniser t, CharacterReader r) {
        if (r.matches('&')) {
            r.advance();
            int[] ref = t.consumeCharacterReference(null, false, false);
            if (ref != null)
                t.emit(ref);
            else
                t.emit('&');
        } else {
            t.transition(Data);
            // splitting before a null could leave a stray space before a later frameset
            if (c != nullChar && t.charPending.data.hasData()) t.emitCharacters();
        }
    }
}

// Estado de dados com caracteres de referência
enum TokeniserState {
    // ...

    private static final char nullChar = '\u0000';
    private static final char eof = CharacterReader.EOF;

    // ...

    // Estado de dados com caracteres de referência
    CharacterReferenceInData {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    }

    // Estado de dados com caracteres de referência
    CharacterReferenceInRcdata {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Rcdata);
        }
    }

    // Método para ler caracteres de referência
    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }
}

// Estado de dados com tag de fim
enum TokeniserState {
    // ...

    private static final char nullChar = '\u0000';
    private static final char eof = CharacterReader.EOF;

    // ...

    // Estado de dados com tag de fim
    RCDATAEndTagOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RCDATAEndTagName, Rcdata);
        }
    }

    // Estado de dados com tag de fim
    RawtextEndTagOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RawtextEndTagName, Rawtext);
        }
    }

    // Estado de dados com tag de fim
    ScriptDataEndTagOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, ScriptDataEndTagName, ScriptData);
        }
    }

    // Método para ler tag de fim
    private static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
        if (r.matchesAsciiAlpha()) {
            t.createTagPending(false);
            t.transition(endTagNameState);
        } else {
            t.emit("</");
            t.transition(textState);
        }
    }
}

// Estado de dados com subconjunto interno do tipo doctype
enum TokeniserState {
    // ...

    private static final char nullChar = '\u0000';
    private static final char eof = CharacterReader.EOF;

    // ...

    // Estado de dados com subconjunto interno do tipo doctype
    DoctypeInternalSubset {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeInternalSubset(t, r, this);
        }
    }

    // Método para ler subconjunto interno do tipo doctype
    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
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