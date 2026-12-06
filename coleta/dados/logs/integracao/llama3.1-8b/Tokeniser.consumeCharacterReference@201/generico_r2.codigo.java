/**
 * Parses a character reference after its leading {@code &} has been consumed.
 * @param additionalAllowedCharacter a character that prevents a reference when it follows {@code &}, or null for none
 * @param inAttribute whether to apply attribute value rules for named references without a semicolon
 * @param peek whether the caller has marked {@code &} for lookahead; suppresses errors and leaves the mark for the caller to rewind
 * @return one or two decoded code points, or null if no reference matched; the array is reused by later calls
 */
int @Nullable [] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    int[] codeRef = codepointHolder;
    if (reader.matchesAnySorted(notCharRefCharsSorted)) {
        if (peek) return null;
        reader.advance();
        return codeRef;
    }

    if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current()) {
        if (peek) return null;
        reader.advance();
        return codeRef;
    }

    if (reader.matches('&') && reader.matchConsume("#")) {
        return consumeNumericReference(codeRef, peek);
    } else if (reader.matches('&')) {
        return consumeNamedReference(codeRef, inAttribute, peek);
    }

    return null;
}

private int @Nullable [] consumeNumericReference(int[] codeRef, boolean peek) {
    boolean isHexMode = reader.matchConsumeIgnoreCase("X");
    String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();
    if (numRef.isEmpty()) {
        characterReferenceError(!peek, "numeric reference with no numerals");
        rewindReference(peek);
        return null;
    }

    if (!reader.matchConsume(";")) {
        characterReferenceError(!peek, "missing semicolon on [&#%s]", numRef); // missing semi
        rewindReference(peek);
        return null;
    }

    int charval = -1;
    try {
        int base = isHexMode ? 16 : 10;
        charval = Integer.parseInt(numRef, base);
    } catch (NumberFormatException ignored) {
        // skip
    }

    if (charval == -1 || charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
        characterReferenceError(!peek, "character [%s] outside of valid range", charval);
        codeRef[0] = replacementChar;
    } else {
        if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
            characterReferenceError(!peek, "character [%s] is not a valid unicode code point", charval);
            charval = win1252Extensions[charval - win1252ExtensionsStart];
        }

        codeRef[0] = charval;
    }

    return codeRef;
}

private int @Nullable [] consumeNamedReference(int[] codeRef, boolean inAttribute, boolean peek) {
    String nameRef = reader.consumeLetterThenDigitSequence();
    boolean looksLegit = reader.matches(';');
    boolean found = (Entities.isBaseNamedEntity(nameRef) || (Entities.isNamedEntity(nameRef) && looksLegit));

    if (!found) {
        rewindReference(peek);
        if (looksLegit) // named with semicolon
            characterReferenceError(!peek, "invalid named reference [%s]", nameRef);
        if (inAttribute) return null;
        // check if there's a base prefix match; consume and use that if so
        String prefix = Entities.findPrefix(nameRef);
        if (prefix.isEmpty()) return null;
        reader.matchConsume(prefix);
        nameRef = prefix;
    }

    if (inAttribute && (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('='))) {
        rewindReference(peek);
        return null;
    }

    if (!reader.matchConsume(";")) {
        characterReferenceError(!peek, "missing semicolon on [&%s]", nameRef); // missing semi
        rewindReference(peek);
        return null;
    }

    int numChars = Entities.codepointsForName(nameRef, multipointHolder);
    if (numChars == 1) {
        codeRef[0] = multipointHolder[0];
        return codeRef;
    } else if (numChars ==2) {
        return multipointHolder;
    } else {
        Validate.fail("Unexpected characters returned for " + nameRef);
        return multipointHolder;
    }
}