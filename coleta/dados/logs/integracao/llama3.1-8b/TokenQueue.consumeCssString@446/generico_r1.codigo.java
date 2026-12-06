/**
 * Consumes a CSS string, handling unescaped and escaped characters, and returns the result.
 * @return the decoded CSS string
 */
private String consumeCssString() {
    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
    return consumeCssStringHelper(quote);
}

private String consumeCssStringHelper(char quote) {
    StringBuilder out = new StringBuilder();
    while (!isEmpty()) {
        char c = consume();
        if (c == quote) return out.toString();
        if (c == '\\') {
            if (isEmpty()) break;
            if (isNewline(current())) {
                char newline = consume();
                if (newline == '\r' && current() == '\n') advance();
            } else consumeCssEscapeSequenceInto(out);
        } else {
            Validate.isFalse(isNewline(c), "Unescaped newline in CSS string");
            out.append(c == Unicode_Null ? Replacement : c);
        }
    }
    throw new IllegalArgumentException("Unclosed CSS string");
}

private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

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