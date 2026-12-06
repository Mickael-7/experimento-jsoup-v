private String consumeCssIdentifier() {
    if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

    String identifier = reader.consumeMatching(TokenQueue::isIdent);
    if (!identifier.isEmpty()) {
        char c = current();
        if (c != Esc && c != Unicode_Null) {
            // If we didn't end on an Esc or a Null, we consumed the whole identifier
            return identifier;
        }
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    StringBuilder out = StringUtil.borrowBuilder();
    if (!identifier.isEmpty()) {
        // Copy the CSS identifier up to the first escape sequence.
        out.append(identifier);
    }

    while (!isEmpty()) {
        char c = current();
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

    String result = StringUtil.releaseBuilder(out);
    reader.consumeWhitespace();
    return result;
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

private boolean matchesCssIdentifier(char... matches) {
    return matchesWord() || reader.matchesAny(matches);
}

private String consumeEscapedCssIdentifier(char... matches) {
    StringBuilder sb = StringUtil.borrowBuilder();
    while (!isEmpty()) {
        char c = current();
        if (c == Esc) {
            advance();
            if (!isEmpty()) sb.append(consume());
            else break;
        } else if (matchesCssIdentifier(matches)) {
            sb.append(c);
            advance();
        } else {
            break;
        }
    }
    return StringUtil.releaseBuilder(sb);
}

private boolean isIdent(char c) {
    return c == Hyphen_Minus || StringUtil.isDigit(c) || isIdentStart(c);
}

private boolean isIdentStart(char c) {
    return c == '_' || StringUtil.isAsciiLetter(c) || isNonAscii(c);
}

private boolean isNonAscii(char c) {
    return c >= '\u0080';
}

private boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private String consumeCssIdentifierHelper() {
    if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

    String identifier = reader.consumeMatching(TokenQueue::isIdent);
    if (!identifier.isEmpty()) {
        char c = current();
        if (c != Esc && c != Unicode_Null) {
            // If we didn't end on an Esc or a Null, we consumed the whole identifier
            return identifier;
        }
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    StringBuilder out = StringUtil.borrowBuilder();
    if (!identifier.isEmpty()) {
        // Copy the CSS identifier up to the first escape sequence.
        out.append(identifier);
    }

    while (!isEmpty()) {
        char c = current();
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

    String result = StringUtil.releaseBuilder(out);
    reader.consumeWhitespace();
    return result;
}

private String consumeCssIdentifier(char... matches) {
    StringBuilder sb = StringUtil.borrowBuilder();
    while (!isEmpty()) {
        char c = current();
        if (matchesCssIdentifier(matches)) {
            sb.append(c);
            advance();
        } else {
            break;
        }
    }
    return StringUtil.releaseBuilder(sb);
}

public String consumeCssIdentifier() {
    return consumeCssIdentifierHelper();
}