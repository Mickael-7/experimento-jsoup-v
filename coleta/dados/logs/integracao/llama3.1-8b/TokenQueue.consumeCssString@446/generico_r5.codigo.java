private String consumeCssString() {
    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");

    StringBuilder out = new StringBuilder();
    boolean consumeUntilQuote = true;

    while (!isEmpty()) {
        if (consumeUntilQuote) {
            char c = consume();
            if (c == quote) {
                consumeUntilQuote = false;
                continue;
            } else if (c == '\\') {
                consumeUntilQuote = false;
                consumeCssEscapeSequenceInto(out);
            } else if (isNewline(c)) {
                throw new IllegalArgumentException("Unescaped newline in CSS string");
            } else {
                out.append(c == Unicode_Null ? Replacement : c);
            }
        } else {
            char c = current();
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
    }
}

public String consumeCssValue() {
    if (matches('\'') || matches('"')) return consumeCssString();
    char first = current();
    Validate.isTrue(first == Unicode_Null || first == '\\' || first == '-' || first == '_' || Character.isLetter(first) || first >= 0x80,
        "Attribute value must be a CSS identifier or quoted string");
    if (first == '-') {
        reader.mark(); // keep the hyphen available while checking the next character
        advance();
        char next = current();
        boolean valid = !isEmpty() && (next == Unicode_Null || next == '-' || next == '_' || next == Esc || Character.isLetter(next) || next >= 0x80);
        reader.rewindToMark();
        Validate.isTrue(valid, "Attribute value must be a CSS identifier or quoted string");
    }
    return consumeCssIdentifier();
}