private String consumeCssString() {
    char quote = consume();
    Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
    StringBuilder out = new StringBuilder();
    while (!isEmpty()) {
        char c = current();
        if (c == quote) {
            advance();
            return out.toString();
        }
        if (c == '\\') {
            if (isEmpty()) {
                throw new IllegalArgumentException("Unclosed CSS string");
            }
            if (isNewline(c)) {
                char newline = consume();
                if (newline == '\r' && current() == '\n') advance();
            } else {
                consumeCssEscapeSequenceInto(out);
            }
        } else {
            Validate.isFalse(isNewline(c), "Unescaped newline in CSS string");
            out.append(c == Unicode_Null ? Replacement : c);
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

// statics below specifically for CSS identifiers:

/**
 * Checks whether a character is a non-ASCII code point.
 *
 * @param c the character to check
 * @return true if the character is a non-ASCII code point, false otherwise
 */
private static boolean isNonAscii(char c) {
    return c >= '\u0080';
}

/**
 * Checks whether a character is an ident-start code point.
 *
 * @param c the character to check
 * @return true if the character is an ident-start code point, false otherwise
 */
private static boolean isIdentStart(char c) {
    return c == '_' || StringUtil.isAsciiLetter(c) || isNonAscii(c);
}

/**
 * Checks whether a character is an ident code point.
 *
 * @param c the character to check
 * @return true if the character is an ident code point, false otherwise
 */
private static boolean isIdent(char c) {
    return c == Hyphen_Minus || StringUtil.isDigit(c) || isIdentStart(c);
}

/**
 * Checks whether a character is a newline.
 *
 * @param c the character to check
 * @return true if the character is a newline, false otherwise
 */
private static boolean isNewline(char c) {
    return c == '\n' || c == '\r' || c == '\f';
}

/**
 * Checks whether a code point is valid.
 *
 * @param codePoint the code point to check
 * @return true if the code point is valid, false otherwise
 */
private static boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

// Novo método para verificar se um caractere é um caractere de identificador CSS
public boolean matchesCssIdentifier() {
    return matchesWord() || reader.matchesAny(CssIdentifierChars);
}

// Novo método para verificar se um caractere é um caractere de identificador CSS
private static final char[] CssIdentifierChars = {'-', '_'};