    AfterDoctypeSystemIdentifier {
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
                case '>':
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                case '[':
                    if (t.syntax == xml) {
                        t.doctypePending.sawInternalSubset = true;
                        t.transition(DoctypeInternalSubset);
                        break;
                    }
                    r.unconsume();
                    t.error(this);
                    t.transition(BogusDoctype);
                    // NOT force quirks
                    break;
                case eof:
                    t.eofError(this);
                    t.doctypePending.forceQuirks = true;
                    t.emitDoctypePending();
                    t.transition(Data);
                    break;
                default:
                    r.unconsume();
                    t.error(this);
                    t.transition(BogusDoctype);
                    // NOT force quirks
            }
        }
    },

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

    DoctypeInternalSubset {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeInternalSubset(t, r, this);
        }
    },
}