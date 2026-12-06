private boolean isHexDigit(char c) {
    return StringUtil.isHexDigit(c);
}

private int consumeHexDigits(StringBuilder out) {
    String hexString = reader.consumeMatching(isHexDigit, 6); // consume up to 6 hex digits
    int codePoint;
    try {
        codePoint = Integer.parseInt(hexString, 16);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Invalid escape sequence: " + hexString, e);
    }
    if (isValidCodePoint(codePoint)) {
        out.appendCodePoint(codePoint);
    } else {
        out.append(Replacement);
    }
    return codePoint;
}

private boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char firstEscaped = consume();
    if (!isHexDigit(firstEscaped)) {
        out.append(firstEscaped);
    } else {
        reader.unconsume(); // put back the first hex digit
        consumeHexDigits(out);
    }
}