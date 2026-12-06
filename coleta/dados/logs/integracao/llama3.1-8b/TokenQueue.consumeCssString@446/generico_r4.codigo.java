private String consumeCssString() {
    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");

    StringBuilder out = new StringBuilder();
    while (!isEmpty()) {
        char c = consume();
        if (c == quote) {
            return out.toString();
        } else if (c == '\\') {
            if (isEmpty()) {
                throw new IllegalArgumentException("Unclosed CSS string");
            }

            consumeCssEscapeSequence(out);
        } else if (isNewline(c)) {
            throw new IllegalArgumentException("Unescaped newline in CSS string");
        } else {
            out.append(c == Unicode_Null ? Replacement : c);
        }
    }

    throw new IllegalArgumentException("Unclosed CSS string");
}

private void consumeCssEscapeSequence(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char firstEscaped = current();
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