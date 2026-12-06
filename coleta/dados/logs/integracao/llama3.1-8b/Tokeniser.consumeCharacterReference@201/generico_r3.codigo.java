/**
 * Parses a character reference after its leading {@code &} has been consumed.
 * @param additionalAllowedCharacter a character that prevents a reference when it follows {@code &}, or null for none
 * @param inAttribute whether to apply attribute value rules for named references without a semicolon
 * @param peek whether the caller has marked {@code &} for lookahead; suppresses errors and leaves the mark for the caller to rewind
 * @return one or two decoded code points, or null if no reference matched; the array is reused by later calls
 */
int @Nullable [] consumeCharacterReference(
    @Nullable Character additionalAllowedCharacter, 
    boolean inAttribute, 
    boolean peek
) {
    if (reader.isEmpty()) {
        return null;
    }

    if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current()) {
        return null;
    }

    if (reader.matchesAnySorted(notCharRefCharsSorted)) {
        return null;
    }

    final int[] codeRef = codepointHolder;

    if (!peek) {
        reader.mark(); // the probe is already marked at '&'
    }

    if (reader.matchConsume("#")) {
        // Numbered reference
        if (!peek) {
            reader.unmark();
        }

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

        // Fix illegal unicode characters to match browser behavior
        if (charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) {
            characterReferenceError(!peek, "character [%s] outside of valid range", charval);
            codeRef[0] = replacementChar;
        } else {
            codeRef[0] = charval;
        }

        return codeRef;
    } else {
        // Named reference
        String nameRef = reader.consumeLetterThenDigitSequence();

        boolean found = Entities.isBaseNamedEntity(nameRef) || (Entities.isNamedEntity(nameRef) && reader.matches(';'));

        if (!found) {
            rewindReference(peek);
            if (reader.matches(';')) {
                characterReferenceError(!peek, "invalid named reference [%s]", nameRef);
            }

            if (inAttribute) {
                return null;
            }

            // Check if there's a base prefix match; consume and use that if so
            String prefix = Entities.findPrefix(nameRef);

            if (prefix.isEmpty()) {
                return null;
            }

            reader.matchConsume(prefix);
            nameRef = prefix;
        }

        if (inAttribute && (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('='))) {
            rewindReference(peek);
            return null;
        }

        if (!peek) {
            reader.unmark();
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
        } else if (numChars == 2) {
            return multipointHolder;
        } else {
            Validate.fail("Unexpected characters returned for " + nameRef);
            return multipointHolder;
        }
    }
}

/**
 * Records a reference error when requested.
 * @param reportError whether to report the error
 * @param message the error message
 * @param args the arguments for the error message
 */
private void characterReferenceError(boolean reportError, String message, Object... args) {
    if (reportError && errors.canAddError()) {
        errors.add(new ParseError(reader, String.format("Invalid character reference: " + message, args)));
    }
}