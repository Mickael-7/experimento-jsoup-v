private String consumeCssIdentifierMatching(String identifier) {
    char c = current();
    if (c != Esc && c != Unicode_Null) {
        return identifier;
    }
    return identifier + consumeCssIdentifierAfterEscape();
}

private boolean isCssIdentifierAfterEscapeChar() {
    return isEmpty() || !matchesAny(CssIdentifierChars);
}

private String consumeCssIdentifierAfterEscape() {
    StringBuilder out = StringUtil.borrowBuilder();
    if (!isCssIdentifierAfterEscapeChar()) {
        out.append(consume());
    }
    while (!isEmpty() && !isCssIdentifierAfterEscapeChar()) {
        char c = current();
        if (c == Unicode_Null) {
            advance();
            out.append(Replacement);
        } else if (c == Esc) {
            reader.mark(); // keep the backslash available if newline lookahead reaches a buffer boundary
            advance();
            if (!isEmpty() && isNewline(current())) {
                // Not a valid escape sequence. This is treated as the end of the CSS identifier.
                reader.rewindToMark();
                break;
            } else {
                reader.unmark();
                consumeCssEscapeSequenceInto(out);
            }
        } else {
            out.append(consume());
        }
    }
    return StringUtil.releaseBuilder(out);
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

private String consumeCssIdentifier() {
    if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");
    return consumeCssIdentifierMatching(reader.consumeMatching(TokenQueue::isIdent));
}