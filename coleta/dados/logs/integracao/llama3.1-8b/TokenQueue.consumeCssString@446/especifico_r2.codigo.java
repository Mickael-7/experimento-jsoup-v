/**
 * Given a CSS string, consume and return whatever is left on the queue.
 *
 * @param cssString the CSS string to consume
 * @return remainder of queue
 */
private String consumeCssString(String cssString) {
    char quote = cssString.charAt(0);
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
    return consumeCssString(quote);
}

/**
 * Consume and return whatever is left on the queue.
 *
 * @param quote the quote character to match
 * @return remainder of queue
 */
private String consumeCssString(char quote) {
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

/**
 * Consume a CSS escape sequence and append it to the provided StringBuilder.
 *
 * @param out the StringBuilder to append the escape sequence to
 */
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

/**
 * Given a CSS identifier, escape any CSS special characters that would otherwise not be valid in a selector.
 *
 * @param identifier the CSS identifier to escape
 * @return the escaped CSS identifier
 */
public String escapeCssIdentifier(String identifier) {
    if (identifier.isEmpty()) return identifier;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(identifier);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            appendEscaped(out, Hyphen_Minus);
        } else {
            out.append(Hyphen_Minus);

            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                // If the character is the second character and is in the range [0-9] (U+0030 to U+0039) and the
                // first character is a "-" (U+002D), then the character escaped as code point.
                appendEscapedCodepoint(out, q.consume());
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        // Note: It's fine to iterate on chars because non-ASCII characters are never escaped. So surrogate pairs
        // are kept intact.
        char c = q.consume();
        if (c == Unicode_Null) {
            // If the character is NULL (U+0000), then the REPLACEMENT CHARACTER (U+FFFD).
            out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            // If the character is in the range [\1-\1f] (U+0001 to U+001F) or is U+007F, then the character
            // escaped as code point.
            appendEscapedCodepoint(out, c);
        } else if (isIdent(c)) {
            // If the character is not handled by one of the above rules and is greater than or equal to U+0080,
            // is "-" (U+002D) or "_" (U+005F), or is in one of the ranges [0-9] (U+0030 to U+0039),
            // [A-Z] (U+0041 to U+005A), or [a-z] (U+0061 to U+007A), then the character itself.
            out.append(c);
        } else {
            // Otherwise, the escaped character.
            appendEscaped(out, c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

private String consumeCssString() {
    return consumeCssString('\'');
}

private String consumeCssString(char quote) {
    // Removed the original implementation and replaced it with a call to the new method
}