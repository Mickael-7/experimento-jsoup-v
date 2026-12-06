/**
 * Parses a character reference after its leading {@code &} has been consumed.
 *
 * @param additionalAllowedCharacter a character that prevents a reference when it follows {@code &}, or null for none
 * @param inAttribute whether to apply attribute value rules for named references without a semicolon
 * @param peek whether the caller has marked {@code &} for lookahead; suppresses errors and leaves the mark for the caller to rewind
 * @return one or two decoded code points, or null if no reference matched; the array is reused by later calls
 */
int @Nullable [] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    return consumeCharacterReference0(additionalAllowedCharacter, inAttribute, peek, reader.pos());
}

private int @Nullable [] consumeCharacterReference0(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek, int probePos) {
    if (reader.isEmpty() || reader.pos() != probePos) {
        return null;
    }
    if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current()) {
        return null;
    }
    if (reader.matchesAnySorted(notCharRefCharsSorted)) {
        return null;
    }

    final int[] codeRef = codepointHolder;
    if (!peek) reader.mark(); // the probe is already marked at '&'
    if (reader.matchConsume("#")) { // numbered
        return consumeCharacterReferenceNumbered(peek, codeRef);
    } else { // named
        return consumeCharacterReferenceNamed(inAttribute, peek, codeRef);
    }
}

private int @Nullable [] consumeCharacterReferenceNumbered(boolean peek, final int[] codeRef) {
    if (!peek) reader.mark(); // the probe is already marked at '#'
    if (reader.matchConsume("X")) {
        codeRef[0] = consumeHexReference(peek, codeRef);
        return codeRef;
    } else {
        codeRef[0] = consumeDigitReference(peek, codeRef);
        return codeRef;
    }
}

private int @Nullable [] consumeCharacterReferenceNamed(boolean inAttribute, boolean peek, final int[] codeRef) {
    String nameRef = consumeNameReference(peek);
    boolean looksLegit = reader.matches(';');
    boolean found = Entities.isBaseNamedEntity(nameRef) || (Entities.isNamedEntity(nameRef) && looksLegit);

    if (!found) {
        rewindReference(peek);
        if (looksLegit) {
            characterReferenceError(!peek, "invalid named reference [%s]", nameRef);
        }
        if (inAttribute) return null;
        String prefix = Entities.findPrefix(nameRef);
        if (prefix.isEmpty()) return null;
        reader.matchConsume(prefix);
        nameRef = prefix;
    }

    if (inAttribute && (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('='))) {
        rewindReference(peek);
        return null;
    }

    if (!peek) reader.unmark();
    if (!reader.matchConsume(";"))
        characterReferenceError(!peek, "missing semicolon on [&%s]", nameRef); // missing semi

    return Entities.codepointsForName(nameRef, codeRef);
}

private int consumeDigitReference(boolean peek, final int[] codeRef) {
    boolean isHexMode = reader.matchConsumeIgnoreCase("X");
    String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();
    if (numRef.isEmpty()) {
        characterReferenceError(!peek, "numeric reference with no numerals");
        rewindReference(peek);
        return replacementChar;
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
        if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
            characterReferenceError(!peek, "character [%s] is not a valid unicode code point", charval);
            charval = win1252Extensions[charval - win1252ExtensionsStart];
        }

        codeRef[0] = charval;
    }

    return codeRef[0];
}

private int consumeHexReference(boolean peek, final int[] codeRef) {
    String numRef = reader.consumeHexSequence();
    if (numRef.isEmpty()) {
        characterReferenceError(!peek, "numeric reference with no numerals");
        rewindReference(peek);
        return replacementChar;
    }

    int charval = Integer.valueOf(numRef, 16);
    if (charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
        characterReferenceError(!peek, "character [%s] outside of valid range", charval);
        codeRef[0] = replacementChar;
    } else {
        if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
            characterReferenceError(!peek, "character [%s] is not a valid unicode code point", charval);
            charval = win1252Extensions[charval - win1252ExtensionsStart];
        }

        codeRef[0] = charval;
    }

    return codeRef[0];
}

private String consumeNameReference(boolean peek) {
    String nameRef = reader.consumeLetterThenDigitSequence();
    boolean looksLegit = reader.matches(';');
    if (Entities.isBaseNamedEntity(nameRef) || (Entities.isNamedEntity(nameRef) && looksLegit)) {
        if (looksLegit) {
            reader.matchConsume(";"); // Consume the semicolon
        }
        return nameRef;
    } else {
        String prefix = Entities.findPrefix(nameRef);
        if (prefix.isEmpty()) return null;
        reader.matchConsume(prefix);
        return prefix;
    }
}

private int consumeNullReference(boolean peek, final int[] codeRef) {
    codeRef[0] = TokeniserState.nullChar;
    return codeRef[0];
}

private int consumeEscapedChar(boolean peek, final int[] codeRef) {
    // todo: implement number replacement table
    // todo: check for extra illegal unicode points as parse errors
    codeRef[0] = reader.consumeEscapedChar();
    return codeRef[0];
}

private int consumeCharReference(boolean peek, final int[] codeRef) {
    if (reader.matchesAnySorted(notCharRefCharsSorted)) {
        return replacementChar;
    }

    if (reader.matchesAnySorted(new char[]{'\\', '<', '>'})) {
        return consumeEscapedChar(peek, codeRef);
    }

    if (reader.matchesAnySorted(new char[]{'^', '}', '\u2028', '\u2029'})) {
        return consumeNullReference(peek, codeRef);
    }

    return consumeCharReference0(peek, codeRef);
}

private int consumeCharReference0(boolean peek, final int[] codeRef) {
    if (reader.matchConsume("#")) {
        return consumeCharacterReferenceNumbered(peek, codeRef);
    } else {
        return consumeCharacterReferenceNamed(false, peek, codeRef);
    }
}

private int @Nullable [] consumeCharacterReferenceNumbered(boolean peek, final int[] codeRef) {
    if (peek) {
        reader.mark();
        reader.advance(); // skip '&'
    }
    if (reader.matchConsume("X")) {
        codeRef[0] = consumeHexReference(peek, codeRef);
        return codeRef;
    } else {
        codeRef[0] = consumeDigitReference(peek, codeRef);
        return codeRef;
    }
}

private int @Nullable [] consumeCharacterReferenceNamed(boolean inAttribute, boolean peek, final int[] codeRef) {
    String nameRef = consumeNameReference(peek);
    boolean looksLegit = reader.matches(';');
    boolean found = Entities.isBaseNamedEntity(nameRef) || (Entities.isNamedEntity(nameRef) && looksLegit);

    if (!found) {
        rewindReference(peek);
        if (looksLegit) {
            characterReferenceError(!peek, "invalid named reference [%s]", nameRef);
        }
        if (inAttribute) return null;
        String prefix = Entities.findPrefix(nameRef);
        if (prefix.isEmpty()) return null;
        reader.matchConsume(prefix);
        nameRef = prefix;
    }

    if (inAttribute && (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('='))) {
        rewindReference(peek);
        return null;
    }

    if (!peek) reader.unmark();
    if (!reader.matchConsume(";"))
        characterReferenceError(!peek, "missing semicolon on [&%s]", nameRef); // missing semi

    return Entities.codepointsForName(nameRef, codeRef);
}

private void rewindReference(boolean peek) {
    reader.rewindToMark();
    if (peek) {
        reader.mark();
        reader.advance(); // resume after '&', leaving its position marked for the probe
    }
}