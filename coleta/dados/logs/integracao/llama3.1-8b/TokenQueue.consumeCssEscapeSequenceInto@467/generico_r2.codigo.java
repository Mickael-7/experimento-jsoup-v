private void consumeCssEscapeSequenceInto(StringBuilder out) {
    int codePoint = consumeCssEscapeSequence();
    if (isValidCodePoint(codePoint)) {
        out.appendCodePoint(codePoint);
    } else {
        out.append(Replacement);
    }
}

private int consumeCssEscapeSequence() {
    if (isEmpty()) {
        reader.unconsume();
        return 0;
    }

    char firstEscaped = consume();
    if (!StringUtil.isHexDigit(firstEscaped)) {
        reader.unconsume();
        return firstEscaped;
    }

    String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6); // consume up to 6 hex digits
    int codePoint;
    try {
        codePoint = Integer.parseInt(hexString, 16);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Invalid escape sequence: " + hexString, e);
    }

    return codePoint;
}