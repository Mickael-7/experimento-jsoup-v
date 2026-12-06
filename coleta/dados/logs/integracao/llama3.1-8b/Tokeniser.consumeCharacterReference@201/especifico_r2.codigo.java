private int[] consumeNumberedCharacterReference() {
    if (!reader.matchConsume("#")) return null;
    boolean isHexMode = reader.matchConsumeIgnoreCase("X");
    String numRef = isHexMode ? reader.consumeHexSequence() : reader.consumeDigitSequence();
    if (numRef.isEmpty()) return null;
    if (!reader.matchConsume(";")) return null;
    int base = isHexMode ? 16 : 10;
    try {
        int charval = Integer.valueOf(numRef, base);
        if (charval > 0x10FFFF || (charval == 0 && syntax == Document.OutputSettings.Syntax.html)) return new int[] {replacementChar};
        if (charval >= win1252ExtensionsStart && charval < win1252ExtensionsStart + win1252Extensions.length) {
            charval = win1252Extensions[charval - win1252ExtensionsStart];
        }
        return new int[] {charval};
    } catch (NumberFormatException ignored) {
        return null;
    }
}

private int[] consumeNamedCharacterReference() {
    String nameRef = reader.consumeLetterThenDigitSequence();
    boolean looksLegit = reader.matches(';');
    if (!Entities.isBaseNamedEntity(nameRef) && !Entities.isNamedEntity(nameRef) || !looksLegit) {
        if (looksLegit) return null;
        String prefix = Entities.findPrefix(nameRef);
        if (prefix.isEmpty()) return null;
        reader.matchConsume(prefix);
        nameRef = prefix;
    }
    if (reader.matchesAsciiAlpha() || reader.matchesDigit() || reader.matches('=')) return null;
    if (!reader.matchConsume(";")) return null;
    int[] codepoints = Entities.codepointsForName(nameRef, new int[2]);
    return codepoints;
}

private int[] consumeCharacterReference(@Nullable Character additionalAllowedCharacter, boolean inAttribute, boolean peek) {
    if (reader.isEmpty()) return null;
    if (additionalAllowedCharacter != null && additionalAllowedCharacter == reader.current()) return null;
    if (reader.matchesAnySorted(notCharRefCharsSorted)) return null;

    if (reader.matchConsume("#")) return consumeNumberedCharacterReference();
    else return consumeNamedCharacterReference();
}

private void characterReferenceError(boolean reportError, String message, Object... args) {
    if (reportError && errors.canAddError())
        errors.add(new ParseError(reader, String.format("Invalid character reference: " + message, args)));
}

private void numericReferenceError() {
    characterReferenceError(false, "numeric reference with no numerals");
}

private void namedReferenceError() {
    characterReferenceError(false, "invalid named reference");
}

private void namedReferenceErrorWithSemicolon() {
    characterReferenceError(false, "invalid named reference with semicolon");
}