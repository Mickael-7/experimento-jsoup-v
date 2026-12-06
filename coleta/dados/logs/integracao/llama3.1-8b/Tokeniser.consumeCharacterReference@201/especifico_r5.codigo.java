/**
 * Parses a character reference after its leading {@code &} has been consumed.
 * @param additionalAllowedCharacter a character that prevents a reference when it follows {@code &}, or null for none
 * @param inAttribute whether to apply attribute value rules for named references without a semicolon
 * @param peek whether the caller has marked {@code &} for lookahead; suppresses errors and leaves the mark for the caller to rewind
 * @return one or two decoded code points, or null if no reference matched; the array is reused by later calls
 */
private int @Nullable [] consumeCharacterReferenceHelper(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    if (reader.isEmpty())
        return null;
    if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current())
        return null;
    if (reader.matchesAnySorted(notCharRefCharsSorted))
        return null;

    final int[] codeRef = codepointHolder;
    if (!peek) reader.mark(); // the probe is already marked at '&'
    return consumeCharacterReferenceHelper2(codeRef, peek);
}

private int @Nullable [] consumeCharacterReferenceHelper2(int[] codeRef, boolean peek) {
    if (reader.matchConsume("#")) { // numbered
        boolean isHexMode = reader.matchConsumeIgnoreCase("X");
        String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();
        if (numRef.isEmpty()) { // didn't match anything
            characterReferenceError(!peek, "numeric reference with no numerals");
            rewindReference(peek);
            return null;
        }

        if (!peek) reader.unmark();
        if (!reader.matchConsume(";"))
            characterReferenceError(!peek, "missing semicolon on [&#%s]", numRef); // missing semi
        int charval = -1;
        try {
            int base = isHexMode ? 16 : 10;
            charval = Integer.valueOf(numRef, base);
        } catch (NumberFormatException ignored) {
            // skip
        }
        // todo: check for extra illegal unicode points as parse errors - described https://html.spec.whatwg.org/multipage/syntax.html#character-references and in Infra
        // The numeric character reference forms described above are allowed to reference any code point excluding U+000D CR, noncharacters, and controls other than ASCII whitespace.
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
        if (inAttribute && (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('='))) {
            // in attributes, don't consume semicolonless references followed by ASCII alphanumeric or equals
            rewindReference(peek);
            return null;
        }

        if (!peek) reader.unmark();
        if (!reader.matchConsume(";"))
            characterReferenceError(!peek, "missing semicolon on [&%s]", nameRef); // missing semi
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
}

private void characterReferenceErrorHelper(boolean reportError, String message, Object... args) {
    if (reportError && errors.canAddError())
        errors.add(new ParseError(reader, String.format("Invalid character reference: " + message, args)));
}

public int @Nullable [] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    return consumeCharacterReferenceHelper(additionalAllowedCharacter, inAttribute, peek);
}

private void rewindReferenceHelper(boolean peek) {
    reader.rewindToMark();
    if (peek) {
        reader.mark();
        reader.advance(); // resume after '&', leaving its position marked for the probe
    }
}

private void characterReferenceErrorHelper(boolean reportError, String message, Object... args) {
    if (reportError && errors.canAddError())
        errors.add(new ParseError(reader, String.format("Invalid character reference: " + message, args)));
}

private boolean isNumberedReference() {
    return reader.matchConsume("#");
}

private boolean isNamedReference() {
    return !isNumberedReference();
}

private boolean isHexMode() {
    return isNumberedReference() && reader.matchConsumeIgnoreCase("X");
}

private boolean isBaseNamedEntity(String nameRef) {
    return Entities.isBaseNamedEntity(nameRef);
}

private boolean isNamedEntity(String nameRef) {
    return Entities.isNamedEntity(nameRef);
}

private boolean isLegitimateNamedReference(String nameRef) {
    return isNamedEntity(nameRef) && reader.matches(';');
}

private boolean isInvalidNamedReference(String nameRef) {
    return !isLegitimateNamedReference(nameRef);
}

private boolean isInAttribute() {
    return inAttribute;
}

private boolean isAfterSemicolon() {
    return reader.matchConsume(';');
}

public int @Nullable [] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    int[] codeRef = codepointHolder;
    if (isNumberedReference()) {
        if (isHexMode()) {
            String numRef = reader.consumeHexSequence();
            if (numRef.isEmpty()) {
                characterReferenceErrorHelper(!peek, "numeric reference with no numerals");
                rewindReferenceHelper(peek);
                return null;
            }
            if (!isAfterSemicolon()) {
                characterReferenceErrorHelper(!peek, "missing semicolon on [&#%s]", numRef); // missing semi
                rewindReferenceHelper(peek);
                return null;
            }
            int charval = Integer.valueOf(numRef, 16);
            if (charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
                characterReferenceErrorHelper(!peek, "character [%s] outside of valid range", charval);
                codeRef[0] = replacementChar;
            } else {
                codeRef[0] = charval;
            }
            return codeRef;
        } else {
            String numRef = reader.consumeDigitSequence();
            if (numRef.isEmpty()) {
                characterReferenceErrorHelper(!peek, "numeric reference with no numerals");
                rewindReferenceHelper(peek);
                return null;
            }
            if (!isAfterSemicolon()) {
                characterReferenceErrorHelper(!peek, "missing semicolon on [&#%s]", numRef); // missing semi
                rewindReferenceHelper(peek);
                return null;
            }
            int charval = Integer.valueOf(numRef, 10);
            if (charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
                characterReferenceErrorHelper(!peek, "character [%s] outside of valid range", charval);
                codeRef[0] = replacementChar;
            } else {
                codeRef[0] = charval;
            }
            return codeRef;
        }
    } else {
        String nameRef = reader.consumeLetterThenDigitSequence();
        if (isBaseNamedEntity(nameRef)) {
            return codeRef;
        } else if (isNamedEntity(nameRef)) {
            if (isLegitimateNamedReference(nameRef)) {
                int numChars = Entities.codepointsForName(nameRef, multipointHolder);
                if (numChars == 1) {
                    codeRef[0] = multipointHolder[0];
                    return codeRef;
                } else if (numChars == 2) {
                    return multipointHolder;
                } else {
                    Validate.fail("Unexpected characters returned for " + nameRef);
                    return multipointHolder;
                }
            } else {
                rewindReferenceHelper(peek);
                return null;
            }
        } else {
            rewindReferenceHelper(peek);
            return null;
        }
    }
}

public int @Nullable [] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    int[] codeRef = codepointHelper(additionalAllowedCharacter, inAttribute, peek);
    if (codeRef == null) {
        return null;
    }
    return codeRef;
}

private int @Nullable [] codepoint