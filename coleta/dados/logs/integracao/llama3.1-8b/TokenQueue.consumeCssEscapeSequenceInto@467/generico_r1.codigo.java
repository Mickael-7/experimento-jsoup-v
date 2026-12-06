private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    // Refactor this logic into a separate method
    consumeCssEscapeSequence(out);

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

private void consumeCssEscapeSequence(StringBuilder out) {
    char firstEscaped = consume();
    if (!StringUtil.isHexDigit(firstEscaped)) {
        out.append(firstEscaped);
    } else {
        reader.unconsume(); // put back the first hex digit
        String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6); // consume up to 6 hex digits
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
    }
}