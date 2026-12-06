/**
 * Given a CSS identifier (such as a tag, ID, or class), escape any CSS special characters that would otherwise not be
 * valid in a selector.
 *
 * @see <a href="https://www.w3.org/TR/cssom-1/#serialize-an-identifier">CSS Object Model, serialize an identifier</a>
 */
public String consumeCssIdentifier() {
    if (isEmpty()) {
        throw new IllegalArgumentException("CSS identifier expected, but end of input found");
    }

    // Fast path for CSS identifiers that don't contain escape sequences.
    String identifier = consumeMatching(TokenQueue::isIdent);
    if (identifier.isEmpty()) {
        throw new IllegalArgumentException("CSS identifier expected, but no valid characters found");
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    StringBuilder out = StringUtil.borrowBuilder();

    if (!identifier.isEmpty()) {
        // Copy the CSS identifier up to the first escape sequence.
        out.append(identifier);
    }

    while (!isEmpty()) {
        if (isEscapeSequenceAvailable()) {
            consumeCssEscapeSequenceInto(out);
        } else if (isIdent(nextChar())) {
            advance();
            appendToOutput(out);
        } else if (nextChar() == Unicode_Null) {
            advance();
            out.append(Replacement);
        } else {
            break;
        }
    }

    return StringUtil.releaseBuilder(out);
}

private boolean isEscapeSequenceAvailable() {
    if (isEmpty()) {
        return false;
    }

    char currentChar = current();
    return currentChar == Esc || currentChar == Unicode_Null;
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

private void appendToOutput(StringBuilder out) {
    out.append(consume());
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
        String hexString = consumeMatching(StringUtil::isHexDigit, 6); // consume up to 6 hex digits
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

private boolean isNewline(char c) {
    return c == '\n' || c == '\r' || c == '\f';
}

private boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private char nextChar() {
    return reader.current();
}

private String consumeMatching(ToIntFunction<String> func, int length) {
    return reader.consumeMatching(func, length);
}

private boolean isEscapeSequenceAvailable() {
    // ...
}