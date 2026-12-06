private boolean isAsciiDigit(char c) {
    return c >= '0' && c <= '9';
}

private boolean isAsciiLetter(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
}

private boolean isNonAscii(char c) {
    return c >= '\u0080';
}

private boolean isHyphenMinus(char c) {
    return c == Hyphen_Minus;
}

private boolean isUnderscore(char c) {
    return c == '_';
}

private boolean isIdentStart(char c) {
    return isAsciiLetter(c) || isNonAscii(c) || isHyphenMinus(c) || isUnderscore(c);
}

private boolean isIdent(char c) {
    return isAsciiDigit(c) || isIdentStart(c);
}

private boolean isEscape(char c) {
    return c == Esc;
}

private boolean isNull(char c) {
    return c == Unicode_Null;
}

private boolean isControl(char c) {
    return c <= '\u001F' || c == '\u007F';
}

private boolean isNewline(char c) {
    return c == '\n' || c == '\r' || c == '\f';
}

private boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private String consumeEscapedCssIdentifier(char... matches) {
    StringBuilder sb = StringUtil.borrowBuilder();
    while (!isEmpty()) {
        char c = current();
        if (isEscape(c)) {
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

private boolean matchesCssIdentifier(char... matches) {
    return matchesWord() || reader.matchesAny(matches);
}

private String consumeHexDigitSequence() {
    return reader.consumeMatching(StringUtil::isHexDigit, 6);
}

private String consumeCodePoint(int codePoint) {
    return Integer.toHexString(codePoint);
}

private String consumeEscapedCodePoint() {
    String hexString = consumeHexDigitSequence();
    int codePoint;
    try {
        codePoint = Integer.parseInt(hexString, 16);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Invalid escape sequence: " + hexString, e);
    }
    if (isValidCodePoint(codePoint)) {
        return consumeCodePoint(codePoint);
    } else {
        return Replacement.toString();
    }
}

private String consumeEscapedChar() {
    if (isEmpty()) {
        return Replacement.toString();
    }

    char firstEscaped = consume();
    if (!StringUtil.isHexDigit(firstEscaped)) {
        return firstEscaped.toString();
    } else {
        reader.unconsume(); // put back the first hex digit
        return consumeEscapedCodePoint();
    }
}

private String consumeNonEscapedIdentifier() {
    StringBuilder sb = StringUtil.borrowBuilder();
    while (!isEmpty()) {
        char c = current();
        if (isIdent(c)) {
            sb.append(consume());
        } else {
            break;
        }
    }
    return StringUtil.releaseBuilder(sb);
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
        } else if (isNull(c)) {
            // https://www.w3.org/TR/css-syntax-3/#input-preprocessing
            advance();
            out.append(Replacement);
        } else if (isEscape(c)) {
            reader.mark(); // keep the backslash available if newline lookahead reaches a buffer boundary
            advance();
            if (!isEmpty() && isNewline(current())) {
                // Not a valid escape sequence. This is treated as the end of the CSS identifier.
                reader.rewindToMark();
                break;
            } else {
                reader.unmark();
                out.append(consumeEscapedChar());
            }
        } else {
            break;
        }
    }
    return StringUtil.releaseBuilder(out);
}