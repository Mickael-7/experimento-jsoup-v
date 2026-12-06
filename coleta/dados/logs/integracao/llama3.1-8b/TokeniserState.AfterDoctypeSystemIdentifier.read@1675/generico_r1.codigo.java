private static final char nullChar = '\u0000';
// char searches. must be sorted, used in inSorted. MUST update TokeniserStateTest if more arrays are added.
private static final char[] attributeNameCharsSorted = new char[]{'\t', '\n', '\f', '\r', ' ', '"', '\'', '/', '<', '=', '>', '?'};
private static final char[] attributeValueUnquoted = new char[]{nullChar, '\t', '\n', '\f', '\r', ' ', '"', '&', '\'', '<', '=', '>', '`'};

private static final char replacementChar = Tokeniser.replacementChar;
private static final String replacementStr = String.valueOf(Tokeniser.replacementChar);
private static final char eof = CharacterReader.EOF;

private static class CharacterReaderWrapper {
    private final CharacterReader characterReader;

    public CharacterReaderWrapper(CharacterReader characterReader) {
        this.characterReader = characterReader;
    }

    public char current() {
        return characterReader.current();
    }

    public void advance() {
        characterReader.advance();
    }

    public char consume() {
        return characterReader.consume();
    }

    public void unconsume() {
        characterReader.unconsume();
    }

    public int pos() {
        return characterReader.pos();
    }

    public boolean isEmpty() {
        return characterReader.isEmpty();
    }

    public boolean matches(char c) {
        return characterReader.matches(c);
    }

    public boolean matchesAny(char... chars) {
        return characterReader.matchesAny(chars);
    }

    public boolean matchConsume(String str) {
        return characterReader.matchConsume(str);
    }

    public boolean matchConsumeIgnoreCase(String str) {
        return characterReader.matchConsumeIgnoreCase(str);
    }

    public boolean matchesAsciiAlpha() {
        return characterReader.matchesAsciiAlpha();
    }

    public boolean matchesAsciiAlphaOrUnderscore() {
        return characterReader.matchesAsciiAlphaOrUnderscore();
    }

    public boolean matchesAnyOf(String str) {
        return characterReader.matchesAnyOf(str);
    }

    public boolean matchesConsecutive(String str) {
        return characterReader.matchesConsecutive(str);
    }

    public boolean matchesConsecutiveIgnoreCase(String str) {
        return characterReader.matchesConsecutiveIgnoreCase(str);
    }

    public String consumeTagName() {
        return characterReader.consumeTagName();
    }

    public String consumeAttributeQuoted(boolean singleQuoted) {
        return characterReader.consumeAttributeQuoted(singleQuoted);
    }

    public String consumeTo(char c) {
        return characterReader.consumeTo(c);
    }

    public String consumeToAny(char... chars) {
        return characterReader.consumeToAny(chars);
    }

    public String consumeRawData() {
        return characterReader.consumeRawData();
    }

    public String consumeData() {
        return characterReader.consumeData();
    }

    public String consumeWhitespace() {
        return characterReader.consumeWhitespace();
    }

    public int consume() {
        return characterReader.consume();
    }

    public int consumeAny(char... chars) {
        return characterReader.consumeAny(chars);
    }

    public int consumeToAny(char... chars) {
        return characterReader.consumeToAny(chars);
    }

    public int consumeMatching(Predicate<Character> predicate) {
        return characterReader.consumeMatching(predicate);
    }

    public int consumeMatching(String str) {
        return characterReader.consumeMatching(str);
    }

    public int consumeMatching(Predicate<Character> predicate, char c) {
        return characterReader.consumeMatching(predicate, c);
    }

    public int consumeMatching(Predicate<Character> predicate, String str) {
        return characterReader.consumeMatching(predicate, str);
    }

    public int[] consumeCharacterReference(char delimiter, boolean allowQuoted, boolean allowNamed) {
        return characterReader.consumeCharacterReference(delimiter, allowQuoted, allowNamed);
    }

    public int[] consumeCharacterReference(char delimiter, boolean allowQuoted, boolean allowNamed, int bufferLength) {
        return characterReader.consumeCharacterReference(delimiter, allowQuoted, allowNamed, bufferLength);
    }

    public int[] consumeCharacterReference(char delimiter, boolean allowQuoted, boolean allowNamed, int bufferLength, Predicate<Character> predicate) {
        return characterReader.consumeCharacterReference(delimiter, allowQuoted, allowNamed, bufferLength, predicate);
    }

    public int[] consumeCharacterReference(char delimiter, boolean allowQuoted, boolean allowNamed, int bufferLength, String str) {
        return characterReader.consumeCharacterReference(delimiter, allowQuoted, allowNamed, bufferLength, str);
    }

    public String consumeLetterSequence() {
        return characterReader.consumeLetterSequence();
    }

    public String consumeMatching(Predicate<Character> predicate) {
        return characterReader.consumeMatching(predicate);
    }

    public String consumeMatching(String str) {
        return characterReader.consumeMatching(str);
    }
}

public static void read(Tokeniser t, CharacterReader r) {
    CharacterReaderWrapper wrapper = new CharacterReaderWrapper(r);
    TokeniserState state = t.state;
    while (true) {
        state.read(t, wrapper);
        if (wrapper.isEmpty()) {
            t.eofError(state);
            break;
        }
        if (wrapper.current() == eof) {
            t.error(state);
            break;
        }
        if (wrapper.matches(eof)) {
            wrapper.advance();
            t.error(state);
            break;
        }
    }
}

public static void readEndTag(Tokeniser t, CharacterReader r, TokeniserState endTagNameState, TokeniserState textState) {
    CharacterReaderWrapper wrapper = new CharacterReaderWrapper(r);
    if (wrapper.matchesAsciiAlpha()) {
        String name = wrapper.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }
    if (!wrapper.isEmpty()) {
        char c = wrapper.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            wrapper.advance();
            t.tagPending.appendTagName(c);
            return;
        }
    }
    if (t.isAppropriateEndTagToken() && !wrapper.isEmpty()) {
        switch (wrapper.current()) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                wrapper.advance();
                t.transition(BeforeAttributeName);
                return;
            case '/':
                wrapper.advance();
                t.transition(SelfClosingStartTag);
                return;
            case '>':
                wrapper.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
        }
    }
    t.emit("</");
    t.emit(t.tagPending.name());
    t.transition(endTagNameState); // reconsume the current character in the text state
}

public static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
    CharacterReaderWrapper wrapper = new CharacterReaderWrapper(r);
    switch (wrapper.current()) {
        case '<':
            t.advanceTransition(advance);
            break;
        case nullChar:
            t.error(current);
            wrapper.advance();
            t.emit(replacementChar);
            break;
        case eof:
            t.emit(new Token.EOF());
            break;
        default:
            String data = wrapper.consumeRawData();
            t.emit(data);
            break;
    }
}

public static void readCharRef(Tokeniser t, TokeniserState advance) {
    CharacterReaderWrapper wrapper = new CharacterReaderWrapper(t.characterReader);
    int[] c = t.consumeCharacterReference(null, false, false);
    if (c == null)
        t.emit('&');
    else
        t.emit(c);
    t.transition(advance);
}

public static void handleDataEndTag(Tokeniser t, CharacterReader r, TokeniserState elseTransition) {
    CharacterReaderWrapper wrapper = new CharacterReaderWrapper(r);
    if (wrapper.matchesAsciiAlpha()) {
        String name = wrapper.consumeLetterSequence();
        t.tagPending.appendTagName(name);
        return;
    }
    if (!wrapper.isEmpty()) {
        char c = wrapper.current();
        if (isCustomEndTagNameChar(c) && t.isAppropriateEndTagPrefix(c)) {
            wrapper.advance();
            t.tagPending.appendTagName(c);
            return;
        }
    }
    if (t.isAppropriateEndTagToken() && !wrapper.isEmpty()) {
        switch (wrapper.current()) {
            case '\t':
            case '\n':
            case '\r':
            case '\f':
            case ' ':
                wrapper.advance();
                t.transition(BeforeAttributeName);
                return;
            case '/':
                wrapper.advance();
                t.transition(SelfClosingStartTag);
                return;
            case '>':
                wrapper.advance();
                t.emitTagPending();
                t.transition(Data);
                return;
        }
    }
    t.emit("</");
    t.emit(t.tagPending.name());
    t.transition(elseTransition); // reconsume the current character in the text state
}

public static void readDoctypeInternalSubset(Tokeniser t, CharacterReader r, TokeniserState current) {
    CharacterReaderWrapper wrapper = new CharacterReaderWrapper(r);
    final byte None = 0, SingleQuote = 1, DoubleQuote = 2, Comment = 3, ProcessingInstruction = 4;
    byte context = None;
    TokenData subset = t.doctypePending.internalSubset;

    while (true) {
        char c = wrapper.consume();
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