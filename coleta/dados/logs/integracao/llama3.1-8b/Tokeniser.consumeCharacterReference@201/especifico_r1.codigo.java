private int[] codepointHolder = new int[1];
private int[] multipointHolder = new int[2];

private int[] consumeCharacterReferenceImpl(int[] codeRef, Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    if (reader.isEmpty()) {
        return null;
    }
    if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current()) {
        return null;
    }
    if (reader.matchesAnySorted(notCharRefCharsSorted)) {
        return null;
    }

    final int[] ref = peek ? codepointHolder : codeRef;
    if (!peek) reader.mark();
    if (reader.matchConsume("#")) {
        return consumeNumberedReference(ref, peek);
    } else {
        return consumeNamedReference(ref, peek);
    }
}

private int[] consumeNumberedReference(int[] codeRef, boolean peek) {
    boolean isHexMode = reader.matchConsumeIgnoreCase("X");
    String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();
    if (numRef.isEmpty()) {
        // didn't match anything
        characterReferenceError(!peek, "numeric reference with no numerals");
        rewindReference(peek);
        return null;
    }

    if (!peek) reader.unmark();
    if (!reader.matchConsume(";")) {
        characterReferenceError(!peek, "missing semicolon on [&#%s]", numRef); // missing semi
        return null;
    }

    int charval = -1;
    try {
        int base = isHexMode ? 16 : 10;
        charval = Integer.valueOf(numRef, base);
    } catch (NumberFormatException ignored) {
        // skip
    }
    if (charval == -1 || charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
        characterReferenceError(!peek, "character [%s] outside of valid range", charval);
        codeRef[0] = replacementChar;
    } else {
        // fix illegal unicode characters to match browser behavior
        if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
            characterReferenceError(!peek, "character [%s] is not a valid unicode code point", charval);
            charval = win1252Extensions[charval - win1252ExtensionsStart];
        }

        // todo: implement number replacement table
        // todo: check for extra illegal unicode points as parse errors
        codeRef[0] = charval;
    }
    return codeRef;
}

private int[] consumeNamedReference(int[] codeRef, boolean peek) {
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
        // in attributes, don't consume semicolonless references followed by ASCII alphanumeric or equals
        rewindReference(peek);
        return null;
    }

    if (!peek) reader.unmark();
    if (!reader.matchConsume(";")) {
        characterReferenceError(!peek, "missing semicolon on [&%s]", nameRef); // missing semi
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

private void characterReferenceError(boolean reportError, String message, Object... args) {
    if (reportError && errors.canAddError())
        errors.add(new ParseError(reader, String.format("Invalid character reference: " + message, args)));
}

private void rewindReference(boolean peek) {
    reader.rewindToMark();
    if (peek) {
        reader.mark();
        reader.advance(); // resume after '&', leaving its position marked for the probe
    }
}

int @Nullable [] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    return consumeCharacterReferenceImpl(codepointHolder, additionalAllowedCharacter, inAttribute, peek);
}