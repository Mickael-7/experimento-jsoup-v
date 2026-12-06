enum TokeniserState {
    // ...

    Data {
        // in data state, gather characters until a character reference or tag is found
        @Override
        void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case '&':
                    t.advanceTransition(CharacterReferenceInData);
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

    // Extrair Função: readCharRef
    CharacterReferenceInData {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Data);
        }
    },

    // Extrair Função: readCharRef
    CharacterReferenceInRcdata {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readCharRef(t, Rcdata);
        }
    },

    // Extrair Função: readRawData
    Rawtext {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, RawtextLessthanSign);
        }
    },

    // Extrair Função: readRawData
    ScriptData {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readRawData(t, r, this, ScriptDataLessthanSign);
        }
    },

    // Extrair Função: readRawData
    PLAINTEXT {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            switch (r.current()) {
                case nullChar:
                    t.error(this);
                    r.advance();
                    t.emit(replacementChar);
                    break;
                case eof:
                    t.emit(new Token.EOF());
                    break;
                default:
                    String data = r.consumeTo(nullChar);
                    t.emit(data);
                    break;
            }
        }
    },

    // Decompor Condicional: readEndTag
    RCDATAEndTagOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RCDATAEndTagName, Rcdata);
        }
    },

    // Decompor Condicional: readEndTag
    RawtextEndTagOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, RawtextEndTagName, Rawtext);
        }
    },

    // Decompor Condicional: readEndTag
    ScriptDataEndTagOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, ScriptDataEndTagName, ScriptData);
        }
    },

    // Decompor Condicional: readEndTag
    ScriptDataEscapedEndTagOpen {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, ScriptDataEscapedEndTagName, ScriptDataEscaped);
        }
    },

    // Decompor Condicional: readEndTag
    ScriptDataDoubleEscapeEnd {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readEndTag(t, r, ScriptDataEscaped, ScriptDataDoubleEscaped);
        }
    },

    // Decompor Condicional: readEndTag
    RCDATAEndTagName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, Rcdata);
        }
    },

    // Decompor Condicional: readEndTag
    RawtextEndTagName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, Rawtext);
        }
    },

    // Decompor Condicional: readEndTag
    ScriptDataEndTagName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, ScriptData);
        }
    },

    // Decompor Condicional: readEndTag
    ScriptDataEscapedEndTagName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, ScriptDataEscaped);
        }
    },

    // Decompor Condicional: readEndTag
    ScriptDataDoubleEscapedEndTagName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            handleDataEndTag(t, r, ScriptDataDoubleEscaped);
        }
    },

    // Decompor Condicional: readEndTag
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

    // Decompor Condicional: readDoctypeInternalSubset
    DoctypeInternalSubset {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeInternalSubset(t, r, this);
        }
    },

    // Decompor Condicional: readDoctypeInternalSubset
    BogusDoctype {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '>':
                    r.advance();
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                case nullChar:
                    t.error(this);
                    r.advance();
                    break;
                case eof:
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                default:
                    r.advance(); // ignore char
            }
        }
    },

    // Decompor Condicional: readDoctypeInternalSubset
    Doctype {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.current();
            switch (c) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    t.advanceTransition(BeforeDoctypeName);
                    break;
                case '>':
                    t.transition(BeforeDoctypeName); // reconsume to report the missing name
                    break;
                case eof:
                    t.eofError(this);
                    t.createDoctypePending();
                    t.doctypePending.forceQuirks = true;
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                default:
                    t.error(this);
                    t.transition(BeforeDoctypeName);
            }
        }
    },

    // Decompor Condicional: readDoctypeInternalSubset
    AfterDoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            if (r.isEmpty()) {
                t.eofError(this);
                t.doctypePending.forceQuirks = true;
                t.emitDoctypePending();
                t.transition(Data);
                return;
            }
            if (r.matchesAny('\t', '\n', '\r', '\f', ' '))
                r.advance(); // ignore whitespace
            else if (r.matches('>')) {
                t.emitDoctypePending();
                t.advanceTransition(Data);
            } else if (t.syntax == xml && r.matches('[')) {
                // special case when in XML parse mode so we can support entity round trop
                t.doctypePending.sawInternalSubset = true;
                t.advanceTransition(DoctypeInternalSubset);
            } else if (r.matchConsumeIgnoreCase(DocumentType.PUBLIC_KEY)) {
                t.doctypePending.pubSysKey = DocumentType.PUBLIC_KEY;
                t.transition(AfterDoctypePublicKeyword);
            } else if (r.matchConsumeIgnoreCase(DocumentType.SYSTEM_KEY)) {
                t.doctypePending.pubSysKey = DocumentType.SYSTEM_KEY;
                t.transition(AfterDoctypeSystemKeyword);
            } else {
                t.error(this);
                t.doctypePending.forceQuirks = true;
                t.transition(BogusDoctype);
            }
        }
    },

    // Decompor Condicional: readDoctypeInternalSubset
    AfterDoctypePublicKeyword {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            char c = r.consume();
            switch (c) {
                case '\t':
                case '\n':
                case '\r':
                case '\f':
                case ' ':
                    t.transition(BeforeDoctypePublicIdentifier);