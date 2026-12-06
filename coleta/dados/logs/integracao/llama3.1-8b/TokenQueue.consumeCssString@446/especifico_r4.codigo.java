private String consumeCssString() {
    if (isEmpty()) {
        throw new IllegalArgumentException("CSS string expected, but end of input found");
    }

    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");

    StringBuilder out = StringUtil.borrowBuilder();
    boolean escaped = false;

    do {
        char c = consume();
        if (escaped) {
            out.append(c);
            escaped = false;
        } else if (c == '\\') {
            escaped = true;
        } else if (c == quote) {
            return out.toString();
        } else {
            out.append(c == Unicode_Null ? Replacement : c);
        }
    } while (!isEmpty());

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