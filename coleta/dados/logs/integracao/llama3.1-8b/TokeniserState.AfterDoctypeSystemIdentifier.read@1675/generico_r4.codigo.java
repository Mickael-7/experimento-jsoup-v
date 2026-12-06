enum TokeniserState {
    // ...

    @Override
    void read(Tokeniser t, CharacterReader r) {
        switch (r.current()) {
            case '&':
                readCharacterReference(t, r, CharacterReferenceInData);
                break;
            case '<':
                readTagOpen(t, r);
                break;
            case nullChar:
                readNullChar(t, r);
                break;
            case eof:
                readEof(t, r);
                break;
            default:
                readData(t, r);
                break;
        }
    }

    private void readCharacterReference(Tokeniser t, CharacterReader r, TokeniserState transition) {
        t.advanceTransition(transition);
        readCharRef(t, transition);
    }

    private void readTagOpen(Tokeniser t, CharacterReader r) {
        char c = r.current();
        switch (c) {
            case '!':
                readMarkupDeclarationOpen(t, r);
                break;
            case '/':
                readEndTagOpen(t, r);
                break;
            case '?':
                readProcessingInstructionOpen(t, r);
                break;
            default:
                readTagName(t, r);
                break;
        }
    }

    private void readNullChar(Tokeniser t, CharacterReader r) {
        t.error(this);
        r.advance();
        t.emit(replacementChar);
    }

    private void readEof(Tokeniser t, CharacterReader r) {
        t.emit(new Token.EOF());
    }

    private void readData(Tokeniser t, CharacterReader r) {
        String data = r.consumeData();
        t.emit(data);
    }

    // ...
}