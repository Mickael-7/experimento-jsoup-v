    /**
     * Consume a CSS string from the queue, handling escapes and quotes.
     * @return The consumed CSS string without the surrounding quotes.
     */
    public String consumeCssString() {
        char quote = consume();
        Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
        StringBuilder out = new StringBuilder();
        while (!isEmpty()) {
            char c = consume();
            if (c == quote) {
                return out.toString();
            }
            if (c == '\\') {
                if (isEmpty()) {
                    out.append(Replacement);
                    continue;
                }
                char next = current();
                if (isNewline(next)) {
                    char newline = consume();
                    if (newline == '\r' && current() == '\n') {
                        advance();
                    }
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

    /**
     * Helper method to consume a CSS escape sequence and append the result to the given StringBuilder.
     * @param out The StringBuilder to append the escaped character to.
     */
    private void consumeCssEscapeSequenceInto(StringBuilder out) {
        char firstEscaped = consume();
        if (!StringUtil.isHexDigit(firstEscaped)) {
            out.append(firstEscaped);
            return;
        }
        reader.unconsume(); // Put back the first hex digit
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
                advance();
                if (!isEmpty() && current() == '\n') {
                    advance();
                }
            } else if (c == ' ' || c == '\t' || isNewline(c)) {
                advance();
            }
        }
    }

    /**
     * Helper method to check if a code point is valid for CSS identifiers.
     * @param codePoint The code point to check.
     * @return true if the code point is valid, false otherwise.
     */
    private static boolean isValidCodePoint(int codePoint) {
        return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
    }

    /**
     * Helper method to check if a character is a newline.
     * @param c The character to check.
     * @return true if the character is a newline, false otherwise.
     */
    private static boolean isNewline(char c) {
        return c == '\n' || c == '\r' || c == '\f';
    }

    /**
     * Helper method to check if a character is a non-ASCII code point.
     * @param c The character to check.
     * @return true if the character is non-ASCII, false otherwise.
     */
    private static boolean isNonAscii(char c) {
        return c >= '\u0080';
    }

    /**
     * Helper method to check if a character is an identifier start.
     * @param c The character to check.
     * @return true if the character is an identifier start, false otherwise.
     */
    private static boolean isIdentStart(char c) {
        return c == '_' || StringUtil.isAsciiLetter(c) || isNonAscii(c);
    }

    /**
     * Helper method to check if a character is an identifier.
     * @param c The character to check.
     * @return true if the character is an identifier, false otherwise.
     */
    private static boolean isIdent(char c) {
        return c == Hyphen_Minus || StringUtil.isDigit(c) || isIdentStart(c);
    }