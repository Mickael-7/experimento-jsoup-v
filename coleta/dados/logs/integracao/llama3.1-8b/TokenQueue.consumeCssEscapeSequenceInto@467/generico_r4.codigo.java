private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        appendEscaped(out, Replacement);
        return;
    }

    char firstEscaped = consume();
    if (!StringUtil.isHexDigit(firstEscaped)) {
        appendEscaped(out, firstEscaped);
    } else {
        reader.unconsume(); // put back the first hex digit
        String hexString = consumeCssHexEscapeSequence();
        int codePoint = parseHexCodePoint(hexString);
        if (isValidCodePoint(codePoint)) {
            out.appendCodePoint(codePoint);
        } else {
            appendEscaped(out, Replacement);
        }

        if (!isEmpty()) {
            char c = current();
            if (c == '\r') {
                // Since there's currently no input preprocessing, check for CRLF here.
                // https://www.w3.org/TR/css-syntax-3/#input-preprocessing
                advance();
                if (!isEmpty() && current() == '\n') advance();
            } else if (c == ' ' || c == '\t' || isNewline(c)) {
                advance();
            }
        }
    }
}

private String consumeCssHexEscapeSequence() {
    StringBuilder out = StringUtil.borrowBuilder();
    while (!isEmpty() && StringUtil.isHexDigit(current())) {
        out.append(consume());
    }
    return StringUtil.releaseBuilder(out);
}

private int parseHexCodePoint(String hexString) {
    try {
        return Integer.parseInt(hexString, 16);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Invalid escape sequence: " + hexString, e);
    }
}