private void consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        out.append(Replacement);
        return;
    }

    char c = consume();
    if (c == '\\') {
        reader.mark(); // keep the backslash available if newline lookahead reaches a buffer boundary
        advance();
        if (isEmpty()) {
            out.append(Replacement);
            return;
        } else {
            reader.unmark();
            consumeCssEscapeSequence(out);
        }
    } else {
        out.append(c == Unicode_Null ? Replacement : c);
    }
}

private void consumeCssEscapeSequence(StringBuilder out) {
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

private void consumeCssEscapeSequenceInto(StringBuilder out) {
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

private boolean isValidCodePoint(int codePoint) {
    return Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private String consumeCssString() {
    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
    StringBuilder out = StringUtil.borrowBuilder();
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
    consumeCssEscapeSequenceInto(out);
}

private String consumeCssIdentifier() {
    if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

    // Fast path for CSS identifiers that don't contain escape sequences.
    String identifier = reader.consumeMatching(TokenQueue::isIdent);
    char c = current();
    if (c != Esc && c != Unicode_Null) {
        // If we didn't end on an Esc or a Null, we consumed the whole identifier
        return identifier;
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    StringBuilder out = StringUtil.borrowBuilder();
    if (!identifier.isEmpty()) {
        // Copy the CSS identifier up to the first escape sequence.
        out.append(identifier);
    }

    while (!isEmpty()) {
        c = current();
        if (isIdent(c)) {
            out.append(consume());
        } else if (c == Unicode_Null) {
            // https://www.w3.org/TR/css-syntax-3/#input-preprocessing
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
            break;
        }
    }
    return StringUtil.releaseBuilder(out);
}