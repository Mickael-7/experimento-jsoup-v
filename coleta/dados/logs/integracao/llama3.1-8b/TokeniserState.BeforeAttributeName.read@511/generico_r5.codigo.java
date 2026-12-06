abstract class TokeniserState {
    // ...

    abstract void read(Tokeniser t, CharacterReader r);

    // ...

    protected static final char nullChar = '\u0000';

    protected static final char[] attributeNameCharsSorted = new char[]{'\t', '\n', '\f', '\r', ' ', '"', '\'', '/', '<', '=', '>', '?'};
    protected static final char[] attributeValueUnquoted = new char[]{nullChar, '\t', '\n', '\f', '\r', ' ', '"', '&', '\'', '<', '=', '>', '`'};

    protected static final char replacementChar = CharacterReader.REPLACEMENT_CHAR;
    protected static final String replacementStr = String.valueOf(replacementChar);
    protected static final char eof = CharacterReader.EOF;

    protected static final String TAG_NAME_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-._:";
    protected static final String TAG_NAME_CHARS_CASE_INSENSITIVE = TAG_NAME_CHARS.toLowerCase();

    protected static final String ATTRIBUTE_NAME_CHARS = TAG_NAME_CHARS + "\t\n\f\r \t\n\f\r \t\n\f\r \t\n\f\r ";
    protected static final String ATTRIBUTE_NAME_CHARS_CASE_INSENSITIVE = ATTRIBUTE_NAME_CHARS.toLowerCase();

    protected static final String ATTRIBUTE_VALUE_UNQUOTED_CHARS = TAG_NAME_CHARS + "\t\n\f\r \t\n\f\r \t\n\f\r \t\n\f\r \t\n\f\r ";

    protected static final String DOCTYPE_PUBLIC_KEYWORD = "PUBLIC";
    protected static final String DOCTYPE_SYSTEM_KEYWORD = "SYSTEM";
    protected static final String DOCTYPE_INTERNAL_SUBSET_KEYWORD = "]]>";

    protected static final String CDATA_SECTION_END = "]]>";

    protected static final String COMMENT_START = "!--";
    protected static final String COMMENT_END = "-->";

    protected static final String PI_START = "?";
    protected static final String PI_TARGET_END = ">";

    protected static final String XML_DECLARATION_START = "<?xml";
    protected static final String XML_DECLARATION_PUBLIC_ID = " PUBLIC";
    protected static final String XML_DECLARATION_SYSTEM_ID = " SYSTEM";

    protected static final String XML_PI_TARGET = "xml";
    protected static final String XML_PI_TARGET_STYLESHEET = "xml-stylesheet";

    protected static final String HTML_PI_TARGET = "html";

    protected static final String DOCTYPE_START = "<!DOCTYPE";
    protected static final String DOCTYPE_NAME = "NAME";
    protected static final String DOCTYPE_PUBLIC = "PUBLIC";
    protected static final String DOCTYPE_SYSTEM = "SYSTEM";
    protected static final String DOCTYPE_INTERNAL_SUBSET = "[CDATA[";
    protected static final String DOCTYPE_INTERNAL_SUBSET_END = "]]>";

    protected static final String CDATA_SECTION_START = "<![CDATA[";
    protected static final String CDATA_SECTION_END = "]]>";

    protected static final String ENTITY_REFERENCE_START = "&";
    protected static final String ENTITY_REFERENCE_END = ";";

    protected static final String CHARACTER_REFERENCE_START = "&#";
    protected static final String CHARACTER_REFERENCE_END = ";";

    protected static final String CHARACTER_REFERENCE_HEX_START = "&#x";
    protected static final String CHARACTER_REFERENCE_HEX_END = ";";

    protected static final String CHARACTER_REFERENCE_DEC_START = "&#";
    protected static final String CHARACTER_REFERENCE_DEC_END = ";";

    protected static final String CHARACTER_REFERENCE_NAME_START = "&";
    protected static final String CHARACTER_REFERENCE_NAME_END = ";";

    protected static final String COMMENT_END_BANG = "--!";
    protected static final String COMMENT_END_DASH = "-->";

    protected static final String DOCTYPE_END = "]]>";

    protected static final String XML_DECLARATION_END = ">";

    protected static final String PI_END = ">";

    protected static final String TAG_NAME_START = "<";
    protected static final String TAG_NAME_END = ">";

    protected static final String ATTRIBUTE_NAME_START = '"';
    protected static final String ATTRIBUTE_NAME_END = '"';

    protected static final String ATTRIBUTE_VALUE_DOUBLE_QUOTE_START = '"';
    protected static final String ATTRIBUTE_VALUE_DOUBLE_QUOTE_END = '"';

    protected static final String ATTRIBUTE_VALUE_SINGLE_QUOTE_START = "'";
    protected static final String ATTRIBUTE_VALUE_SINGLE_QUOTE_END = "'";

    protected static final String ENTITY_REFERENCE_NAME = "ENTITY";
    protected static final String CHARACTER_REFERENCE_NAME = "CHARACTER";
    protected static final String CHARACTER_REFERENCE_HEX_NAME = "HEX";
    protected static final String CHARACTER_REFERENCE_DEC_NAME = "DEC";
    protected static final String CHARACTER_REFERENCE_NAME_CASE_INSENSITIVE = CHARACTER_REFERENCE_NAME.toLowerCase();

    protected static final String ENTITY_REFERENCE_VALUE = "ENTITY";
    protected static final String CHARACTER_REFERENCE_VALUE = "CHARACTER";
    protected static final String CHARACTER_REFERENCE_HEX_VALUE = "HEX";
    protected static final String CHARACTER_REFERENCE_DEC_VALUE = "DEC";
    protected static final String CHARACTER_REFERENCE_VALUE_CASE_INSENSITIVE = CHARACTER_REFERENCE_VALUE.toLowerCase();

    // ...

    private static void readRawData(Tokeniser t, CharacterReader r, TokeniserState current, TokeniserState advance) {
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

    private static void readCharRef(Tokeniser t, TokeniserState advance) {
        int[] c = t.consumeCharacterReference(null, false, false);
        if (c == null)
            t.emit('&');
        else
            t.emit(c);
        t.transition(advance);
    }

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

    private static void handleDataDoubleEscapeTag(Tokeniser t, CharacterReader r, TokeniserState primary, TokeniserState fallback) {
        if (r.matchesAsciiAlpha()) {
            String name = r.consumeLetterSequence();