private int @Nullable [] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    if (reader.isEmpty())
        return null;
    if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current())
        return null;
    if (reader.matchesAnySorted(notCharRefCharsSorted))
        return null;

    String ref = consumeCharacterReferenceInternal(peek);
    if (ref == null)
        return null;

    if (inAttribute && (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('='))) {
        rewindReference(peek);
        return null;
    }

    if (!reader.matchConsume(";"))
        characterReferenceError(!peek, "missing semicolon on [&%s]", ref); // missing semi

    return Entities.codepointsForName(ref, multipointHolder);
}

private String consumeCharacterReferenceInternal(boolean peek) {
    if (reader.matchConsume("#")) { // numbered
        boolean isHexMode = reader.matchConsumeIgnoreCase("X");
        String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();
        if (numRef.isEmpty()) { // didn't match anything
            characterReferenceError(!peek, "numeric reference with no numerals");
            rewindReference(peek);
            return null;
        }

        if (!peek) reader.unmark();
        int charval = parseNumericReference(numRef, isHexMode);
        if (charval == -1 || charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
            characterReferenceError(!peek, "character [%s] outside of valid range", charval);
            return String.valueOf(replacementChar);
        } else {
            // fix illegal unicode characters to match browser behavior
            if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
                characterReferenceError(!peek, "character [%s] is not a valid unicode code point", charval);
                charval = win1252Extensions[charval - win1252ExtensionsStart];
            }

            // todo: implement number replacement table
            // todo: check for extra illegal unicode points as parse errors
            return String.valueOf(charval);
        }
    } else { // named
        // get as many letters as possible, and look for matching entities.
        String nameRef = reader.consumeLetterThenDigitSequence();
        boolean looksLegit = reader.matches(';');
        // found if a base named entity without a ;, or an extended entity with the ;.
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
        return nameRef;
    }
}

private int parseNumericReference(String numRef, boolean isHexMode) {
    try {
        int base = isHexMode ? 16 : 10;
        return Integer.parseInt(numRef, base);
    } catch (NumberFormatException ignored) {
        return -1;
    }
}