int[] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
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
        reader.mark();
    }

    if (reader.matchConsume("#")) { // numbered
        boolean isHexMode = reader.matchConsumeIgnoreCase("X");
        String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();

        if (numRef.isEmpty()) {
            characterReferenceError(!peek, "numeric reference with no numerals");
            rewindReference(peek);
            return null;
        }

        if (!peek) {
            reader.unmark();
        }

        if (!reader.matchConsume(";")) {
            characterReferenceError(!peek, "missing semicolon on [&#%s]", numRef);
            rewindReference(peek);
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
            if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
                characterReferenceError(!peek, "character [%s] is not a valid unicode code point", charval);
                charval = win1252Extensions[charval - win1252ExtensionsStart];
            }

            codeRef[0] = charval;
        }

        return codeRef;
    } else { // named
        String nameRef = reader.consumeLetterThenDigitSequence();
        boolean looksLegit = reader.matches(';');
        boolean found = (Entities.isBaseNamedEntity(nameRef) || (Entities.isNamedEntity(nameRef) && looksLegit));

        if (!found) {
            rewindReference(peek);
            if (looksLegit) {
                characterReferenceError(!peek, "invalid named reference [%s]", nameRef);
            }
            if (inAttribute) {
                return null;
            }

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
            characterReferenceError(!peek, "missing semicolon on [&%s]", nameRef);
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