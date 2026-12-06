private boolean isDigit(char c) {
    return Character.isDigit(c);
}

private boolean isNonAscii(char c) {
    return c >= '\u0080';
}

private boolean isIdentStart(char c) {
    return c == '_' || isAsciiLetter(c) || isNonAscii(c);
}

private boolean isIdent(char c) {
    return c == Hyphen_Minus || isDigit(c) || isIdentStart(c);
}

private boolean isNewline(char c) {
    return c == '\n' || c == '\r' || c == '\f';
}

private boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private boolean isEmpty() {
    return reader.isEmpty();
}

private char consume() {
    return reader.consume();
}

private char current() {
    return reader.current();
}

private boolean matches(char c) {
    return reader.matches(c);
}

private String consumeCssIdentifier() {
    if (isEmpty()) {
        throw new IllegalArgumentException("CSS identifier expected, but end of input found");
    }

    char firstChar = consume();
    if (firstChar == Hyphen_Minus) {
        return consumeHyphenMinusCssIdentifier();
    } else if (isDigit(firstChar)) {
        return consumeDigitCssIdentifier();
    } else if (isIdentStart(firstChar)) {
        return consumeIdentCssIdentifier();
    } else {
        throw new IllegalArgumentException("Invalid CSS identifier");
    }
}

private String consumeHyphenMinusCssIdentifier() {
    if (isEmpty()) {
        return String.valueOf(Hyphen_Minus);
    }

    char secondChar = current();
    if (isDigit(secondChar)) {
        return appendEscapedCodepoint(Hyphen_Minus, secondChar);
    } else {
        return appendEscaped(Hyphen_Minus);
    }
}

private String consumeDigitCssIdentifier() {
    return appendEscapedCodepoint(consume(), current());
}

private String consumeIdentCssIdentifier() {
    StringBuilder out = StringUtil.borrowBuilder();
    while (!isEmpty()) {
        char c = current();
        if (isIdent(c)) {
            out.append(consume());
        } else if (c == Unicode_Null) {
            advance();
            out.append(Replacement);
        } else if (c == Esc) {
            consumeCssEscapeSequenceInto(out);
        } else {
            break;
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
    if (!isHexDigit(firstEscaped)) {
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

private String appendEscaped(char c) {
    return appendEscapedCodepoint(Esc, c);
}

private String appendEscapedCodepoint(char c1, char c2) {
    return Esc + Integer.toHexString(c2) + ' ';
}

private boolean isHexDigit(char c) {
    return Character.isLetterOrDigit(c) && (c >= '0' && c <= '9' || c >= 'A' && c <= 'F' || c >= 'a' && c <= 'f');
}