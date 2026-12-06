enum TokeniserState {
    // ...

    abstract void read(Tokeniser t, CharacterReader r);

    // ...

    static void readData(Tokeniser t, CharacterReader r) {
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

    static void readWhitespace(Tokeniser t, CharacterReader r) {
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

    static void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }

    static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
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

    // ...
}

class Tokeniser {
    // ...

    void advanceTransition(TokeniserState transition) {
        currentTransition = transition;
        currentTransition.read(this, reader);
    }

    // ...
}

class CharacterReader {
    // ...

    String consumeData() {
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = current();
            if (c == nullChar || c == eof) break;
            sb.append(c);
            advance();
        }
        return sb.toString();
    }

    String consumeRawData() {
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = current();
            if (c == '<' || c == nullChar || c == eof) break;
            sb.append(c);
            advance();
        }
        return sb.toString();
    }

    // ...
}