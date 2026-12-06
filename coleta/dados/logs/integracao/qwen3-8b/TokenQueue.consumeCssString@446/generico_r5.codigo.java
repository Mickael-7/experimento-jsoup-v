    /**
     * Consume a CSS identifier (ID or class) off the queue.
     * <p>Note: For backwards compatibility this method supports improperly formatted CSS identifiers, e.g. {@code 1} instead
     * of {@code \31}.</p>
     *
     * @return The unescaped identifier.
     * @throws IllegalArgumentException if an invalid escape sequence was found. Afterward, the state of the TokenQueue
     *         is undefined.
     * @see <a href="https://www.w3.org/TR/css-syntax-3/#consume-name">CSS Syntax Module Level 3, Consume an ident sequence</a>
     * @see <a href="https://www.w3.org/TR/css-syntax-3/#typedef-ident-token">CSS Syntax Module Level 3, ident-token</a>
     */
    public String consumeCssIdentifier() {
        if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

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

    /**
     * Consume a quoted CSS string or an unquoted CSS identifier, resolving escapes and removing surrounding quotes.
     *
     * @return the decoded value
     * @throws IllegalArgumentException if a valid value is not at the current position
     * @since 1.24.1
     */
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
        String value = consumeCssIdentifier();
        Validate.notEmpty(value, "Attribute value expected");
        return value;
    }

    /**
     * When {@code extended} is true, consume unquoted text up to unescaped whitespace or the end of input.
     * Resolve CSS escapes, but treat quotes as literal characters. Otherwise, use {@link #consumeCssValue()}.
     *
     * @param extended whether to allow unquoted text beyond CSS identifiers
     * @return the decoded value
     * @since 1.24.1
     */
    public String consumeCssValue(boolean extended) {
        if (!extended) return consumeCssValue();
        StringBuilder out = new StringBuilder();
        while (!isEmpty() && !matchesWhitespace()) {
            char c = consume();
            if (c == Esc) {
                Validate.isFalse(!isEmpty() && isNewline(current()), "Invalid escape in unquoted attribute value");
                consumeCssEscapeSequenceInto(out);
            } else {
                out.append(c == Unicode_Null ? Replacement : c);
            }
        }
        Validate.isTrue(out.length() != 0, "Attribute value expected");
        return out.toString();
    }

    private String consumeCssString() {
        char quote = consume();
        Validate.isTrue(quote == '\'' || quote == '"', "CSS string must start with a quote");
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

    // https://www.w3.org/TR/css-syntax-3/#non-ascii-code-point
    private static boolean isNonAscii(char c) {
        return c >= '\u0080';
    }

    // https://www.w3.org/TR/css-syntax-3/#ident-start-code-point
    private static boolean isIdentStart(char c) {
        return c == '_' || StringUtil.isAsciiLetter(c) || isNonAscii(c);
    }

    // https://www.w3.org/TR/css-syntax-3/#ident-code-point
    private static boolean isIdent(char c) {
        return c == Hyphen_Minus || StringUtil.isDigit(c) || isIdentStart(c);
    }

    // https://www.w3.org/TR/css-syntax-3/#newline
    // Note: currently there's no preprocessing happening.
    private static boolean isNewline(char c) {
        return c == '\n' || c == '\r' || c == '\f';
    }

    // https://www.w3.org/TR/css-syntax-3/#consume-an-escaped-code-point
    private static boolean isValidCodePoint(int codePoint) {
        return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
    }

    private static final char[] CssIdentifierChars = {'-', '_'};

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

    private boolean matchesCssIdentifier(char... matches) {
        return matchesWord() || reader.matchesAny(matches);
    }