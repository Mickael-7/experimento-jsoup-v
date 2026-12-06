enum TokeniserState {
    // ...

    AttributeValue_unquoted {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readAttributeValue_unquoted(t, r, this, Data);
        }
    },
    // ...

    private static void readAttributeValue_unquoted(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState textState) {
        int pos = r.pos();
        String value = r.consumeToAnySorted(attributeValueUnquoted);
        if (value.length() > 0)
            t.tagPending.appendAttributeValue(value, pos, r.pos());

        pos = r.pos();
        char c = r.consume();
        switch (c) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                t.transition(BeforeAttributeName);
                break;
            case '&':
                int[] ref = t.consumeCharacterReference('>', true, false);
                if (ref != null)
                    t.tagPending.appendAttributeValue(ref, pos, r.pos());
                else
                    t.tagPending.appendAttributeValue('&', pos, r.pos());
                break;
            case '>':
                t.emitTagPending();
                t.transition(Data);
                break;
            case nullChar:
                t.error(this);
                t.tagPending.appendAttributeValue(replacementChar, pos, r.pos());
                break;
            case eof:
                t.eofError(this);
                t.transition(Data);
                break;
            case '"':
            case '\'':
            case '<':
            case '=':
            case '`':
                t.error(this);
                t.tagPending.appendAttributeValue(c, pos, r.pos());
                break;
            default: // hit end of buffer in first read, still in attribute
                t.tagPending.appendAttributeValue(c, pos, r.pos());
        }
    }
}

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
    // ...
}

enum TokeniserState {
    // ...

    DoctypeInternalSubset {
        @Override
        void read(Tokeniser t, CharacterReader r) {
            readDoctypeInternalSubset(t, r, this);
        }
    },
    // ...
}

enum TokeniserState {
    // ...

    private static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
        final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
        byte context = None;
        TokenData subset = t.doctypePending.internalSubset;

        while (true) {
            char c = r.consume();
            switch (c) {
                case '\'':
                    subset.append(c);
                    if  (context == None) context = SingleQuote;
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

public class Tokeniser {
    // ...

    public void advanceTransition(TokeniserState state) {
        advanceTransition(state, null);
    }

    public void advanceTransition(TokeniserState state, Token data) {
        current = state;
        if (data != null) {
            dataBuffer.append(data);
        }
        current.read(this, r);
    }

    // ...
}

public class CharacterReader {
    // ...

    public char current() {
        if (pos >= len) {
            return EOF;
        }
        return chars[pos];
    }

    public char consume() {
        if (pos >= len) {
            return EOF;
        }
        return chars[pos++];
    }

    public char consumeWhitespace() {
        while (pos < len && StringUtil.isWhitespace(chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return EOF;
        }
        return chars[pos];
    }

    public char consumeTagName() {
        while (pos < len && !StringUtil.isTagName(chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return EOF;
        }
        return chars[pos];
    }

    public String consumeData() {
        int start = pos;
        while (pos < len && !StringUtil.isWhitespace(chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public String consumeTo(char c) {
        int start = pos;
        while (pos < len && chars[pos] != c) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public String consumeToAny(char... chars) {
        int start = pos;
        while (pos < len && !isAny(chars, chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public String consumeToAnySorted(char[] chars) {
        int start = pos;
        while (pos < len && !isAnySorted(chars, chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public String consumeAttributeQuoted(boolean singleQuoted) {
        int start = pos;
        boolean quoteChar = singleQuoted ? '\'' : '"';
        while (pos < len && chars[pos] != quoteChar) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public String consumeRawData() {
        int start = pos;
        while (pos < len && !StringUtil.isWhitespace(chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public String consumeLetterSequence() {
        int start = pos;
        while (pos < len && isLetter(chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public String consumeMatching(Predicate<Character> predicate) {
        int start = pos;
        while (pos < len && predicate.test(chars[pos])) {
            pos++;
        }
        if (pos >= len) {
            return chars.substring(start, len);
        }
        return chars.substring(start, pos);
    }

    public char[] chars = new char[1024];
    public int pos = 0;
    public int len = 0;
    public static final char EOF = '\u0010';
}