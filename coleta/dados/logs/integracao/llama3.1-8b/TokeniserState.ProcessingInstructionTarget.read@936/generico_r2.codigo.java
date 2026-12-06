public enum ProcessingInstructionTarget {
    ...

    private static final String PUBLIC_KEY = "PUBLIC";
    private static final String SYSTEM_KEY = "SYSTEM";

    private static final char nullChar = '\u0000';
    private static final String attributeNameCharsSorted = new String("\t\n\f\r \t\"'/<=>?");
    private static final String attributeValueUnquoted = new String("\t\n\f\r \t\"&'<=>`");

    private static final char replacementChar = Tokeniser.replacementChar;
    private static final String replacementStr = String.valueOf(Tokeniser.replacementChar);
    private static final char eof = CharacterReader.EOF;

    public static void read(Tokeniser t, CharacterReader r) {
        switch (t.piPending.target()) {
            case PUBLIC_KEY:
                handlePublicKey(t, r);
                break;
            case SYSTEM_KEY:
                handleSystemKey(t, r);
                break;
            default:
                handleUnknownKey(t, r);
                break;
        }
    }

    private static void handlePublicKey(Tokeniser t, CharacterReader r) {
        handlePublicIdentifier(t, r, PUBLIC_KEY);
    }

    private static void handleSystemKey(Tokeniser t, CharacterReader r) {
        handlePublicIdentifier(t, r, SYSTEM_KEY);
    }

    private static void handleUnknownKey(Tokeniser t, CharacterReader r) {
        handleUnknownIdentifier(t, r);
    }

    private static void handlePublicIdentifier(Tokeniser t, CharacterReader r, String key) {
        handleIdentifier(t, r, key, PUBLIC_IDENTIFIER);
    }

    private static void handleUnknownIdentifier(Tokeniser t, CharacterReader r) {
        handleIdentifier(t, r, null, null);
    }

    private static void handleIdentifier(Tokeniser t, CharacterReader r, String key, String type) {
        char c = r.current();
        if (isWhitespace(c)) {
            r.advance();
            if (key != null) {
                t.piPending.append(r.consumeToAnySorted(attributeNameCharsSorted));
            } else {
                handleUnknownIdentifier(t, r);
            }
            return;
        }

        if (key != null && r.matches(key)) {
            r.advance();
            t.piPending.append(key);
            t.transition(AfterIdentifier);
            return;
        }

        if (c == '"') {
            t.transition(IdentifierDoubleQuoted);
            return;
        }

        if (c == '\'') {
            t.transition(IdentifierSingleQuoted);
            return;
        }

        if (c == '>') {
            t.error(this);
            t.piPending.append(replacementChar);
            return;
        }

        r.unconsume();
        t.error(this);
        t.transition(BogusDoctype);
    }

    private static void handleIdentifierDoubleQuoted(Tokeniser t, CharacterReader r) {
        handleIdentifierQuoted(t, r, r.consumeToAnySorted(attributeNameCharsSorted), DoubleQuoted);
    }

    private static void handleIdentifierSingleQuoted(Tokeniser t, CharacterReader r) {
        handleIdentifierQuoted(t, r, r.consumeToAnySorted(attributeNameCharsSorted), SingleQuoted);
    }

    private static void handleIdentifierQuoted(Tokeniser t, CharacterReader r, String value, String type) {
        char c = r.current();
        if (c == '"') {
            t.transition(AfterIdentifier);
            return;
        }

        if (c == nullChar) {
            t.error(this);
            t.piPending.append(replacementChar);
            return;
        }

        if (c == '>') {
            t.error(this);
            t.piPending.append(replacementChar);
            return;
        }

        t.piPending.append(c);
        t.transition(type);
    }

    private static void handleAfterIdentifier(Tokeniser t, CharacterReader r) {
        char c = r.current();
        if (c == '>') {
            t.emitPiPending();
            t.transition(Data);
            return;
        }

        if (c == '[') {
            t.doctypePending.sawInternalSubset = true;
            t.transition(DoctypeInternalSubset);
            return;
        }

        if (c == nullChar) {
            t.error(this);
            r.advance();
            t.piPending.append(replacementChar);
            return;
        }

        t.piPending.append(c);
        t.transition(AfterIdentifier);
    }

    private static boolean isWhitespace(char c) {
        return c == '\t' || c == '\n' || c == '\r' || c == ' ';
    }
}