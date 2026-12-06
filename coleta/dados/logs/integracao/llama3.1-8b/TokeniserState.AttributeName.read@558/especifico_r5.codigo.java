enum TokeniserState {
    // ...

    BeforeDoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            if (r.matchesAsciiAlpha()) {
                t.createDoctypePending();
                t.transition(DoctypeName);
                return;
            }
            char c = r.current();
            if (isWhitespace(c)) {
                r.advance();
                return;
            }
            if (c == '>') {
                t.error(this);
                t.createDoctypePending();
                t.doctypePending.forceQuirks = true;
                r.advance();
                t.emitDoctypePending();
                t.transition(Data);
                return;
            }
            t.error(this);
            t.createDoctypePending();
            t.doctypePending.name.append(c);
            t.transition(DoctypeName);
        }
    },

    DoctypeName {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            if (r.matchesAsciiAlpha()) {
                String name = r.consumeLetterSequence();
                t.doctypePending.name.append(name);
                return;
            }
            char c = r.consume();
            if (c == '>') {
                t.emitDoctypePending();
                t.transition(Data);
                return;
            }
            t.doctypePending.name.append(c);
        }
    },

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
            if (r.matchesAny('\t', '\n', '\r', '\f', ' ')) {
                r.advance(); // ignore whitespace
                return;
            }
            if (r.matches('>')) {
                t.emitDoctypePending();
                t.advanceTransition(Data);
                return;
            }
            if (t.syntax == xml && r.matches('[')) {
                t.doctypePending.sawInternalSubset = true;
                t.advanceTransition(DoctypeInternalSubset);
                return;
            }
            t.error(this);
            t.doctypePending.forceQuirks = true;
            t.transition(BogusDoctype);
        }
    },

    // ...

    private static boolean isWhitespace(char c) {
        return c == '\t' || c == '\n' || c == '\r' || c == ' ' || c == '\f';
    }
}