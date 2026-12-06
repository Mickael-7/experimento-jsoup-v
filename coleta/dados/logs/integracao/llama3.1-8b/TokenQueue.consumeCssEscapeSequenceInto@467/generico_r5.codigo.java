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
        return 0;
    }

    char firstEscaped = consume();
    if (!StringUtil.isHexDigit(firstEscaped)) {
        return firstEscaped;
    } else {
        reader.unconsume(); // put back the first hex digit
        String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6); // consume up to 6 hex digits
        int codePoint;
        try {
            codePoint = Integer.parseInt(hexString, 16);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid escape sequence: " + hexString, e);
        }
        return codePoint;
    }
}