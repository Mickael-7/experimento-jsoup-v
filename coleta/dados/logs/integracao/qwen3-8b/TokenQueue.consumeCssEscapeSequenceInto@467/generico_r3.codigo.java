private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char firstEscaped = consume();
    if (!StringUtil.isHexDigit(firstEscaped)) {
        out.append(firstEscaped);
        return;
    }

    reader.unconsume();
    String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6);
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

    if (!isEmpty()) {
        char c = current();
        if (c == '\r') {
            advance();
            if (!isEmpty() && current() == '\n') advance();
        } else if (c == ' ' || c == '\t' || isNewline(c)) {
            advance();
        }
    }
}