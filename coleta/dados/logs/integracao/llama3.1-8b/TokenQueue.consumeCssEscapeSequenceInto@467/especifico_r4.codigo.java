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

private boolean isEscapedChar(char c) {
    return c == Esc || c == Unicode_Null;
}

private boolean isHexDigit(char c) {
    return StringUtil.isHexDigit(c) && c != Esc;
}

private boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}

private void appendEscaped(StringBuilder out, char c) {
    out.append(Esc).append(c);
}

private void appendEscapedCodepoint(StringBuilder out, char c) {
    out.append(Esc).append(Integer.toHexString(c)).append(' ');
}

private String consumeCssEscapeSequenceInto(StringBuilder out) {
    if (isEmpty()) {
        appendEscaped(out, Replacement);
        return out.toString();
    }

    char c = consume();
    if (isEscapedChar(c)) {
        reader.unconsume();
        if (isHexDigit(c)) {
            String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6);
            int codePoint;
            try {
                codePoint = Integer.parseInt(hexString, 16);
            } catch (NumberFormatException e) {
                appendEscaped(out, Replacement);
                return out.toString();
            }
            if (isValidCodePoint(codePoint)) {
                appendEscapedCodepoint(out, (char) codePoint);
            } else {
                appendEscaped(out, Replacement);
            }
        } else {
            appendEscaped(out, c);
        }
    } else {
        out.append(c);
    }
    return out.toString();
}

/**
 * Consume a CSS identifier (ID or class) off the queue.
 * <p>Note: For backwards compatibility this method supports improperly formatted CSS identifiers, e.g. {@code 1} instead
 * of {@code \31}.</p>

 @return The unescaped identifier.
 @throws IllegalArgumentException if an invalid escape sequence was found. Afterward, the state of the TokenQueue
 is undefined.
 @see <a href="https://www.w3.org/TR/css-syntax-3/#consume-name">CSS Syntax Module Level 3, Consume an ident sequence</a>
 @see <a href="https://www.w3.org/TR/css-syntax-3/#typedef-ident-token">CSS Syntax Module Level 3, ident-token</a>
 */
public String consumeCssIdentifier() {
    if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

    // Fast path for CSS identifiers that don't contain escape sequences.
    String identifier = reader.consumeMatching(TokenQueue::isIdent);
    char c = current();
    if (c != Esc && c != Unicode_Null) {
        // If we didn't end on an Esc or a Null, we consumed the whole identifier
        return identifier;
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    return consumeCssEscapeSequence();
}

private String consumeCssEscapeSequence() {
    if (isEmpty()) {
        return Replacement;
    }

    char c = consume();
    if (isEscapedChar(c)) {
        reader.unconsume();
        if (isHexDigit(c)) {
            String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6);
            int codePoint;
            try {
                codePoint = Integer.parseInt(hexString, 16);
            } catch (NumberFormatException e) {
                return Replacement;
            }
            if (isValidCodePoint(codePoint)) {
                return String.valueOf((char) codePoint);
            } else {
                return Replacement;
            }
        } else {
            return String.valueOf(c);
        }
    } else {
        return String.valueOf(c);
    }
}

/**
 * Consume a CSS identifier (ID or class) off the queue.
 * <p>Note: For backwards compatibility this method supports improperly formatted CSS identifiers, e.g. {@code 1} instead
 * of {@code \31}.</p>

 @return The unescaped identifier.
 @throws IllegalArgumentException if an invalid escape sequence was found. Afterward, the state of the TokenQueue
 is undefined.
 @see <a href="https://www.w3.org/TR/css-syntax-3/#consume-name">CSS Syntax Module Level 3, Consume an ident sequence</a>
 @see <a href="https://www.w3.org/TR/css-syntax-3/#typedef-ident-token">CSS Syntax Module Level 3, ident-token</a>
 */
public String consumeCssIdentifier() {
    if (isEmpty()) throw new IllegalArgumentException("CSS identifier expected, but end of input found");

    // Fast path for CSS identifiers that don't contain escape sequences.
    String identifier = reader.consumeMatching(TokenQueue::isIdent);
    char c = current();
    if (c != Esc && c != Unicode_Null) {
        // If we didn't end on an Esc or a Null, we consumed the whole identifier
        return identifier;
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    StringBuilder out = new StringBuilder();
    while (!isEmpty()) {
        c = current();
        if (c == Esc) {
            reader.mark(); // keep the backslash available if newline lookahead reaches a buffer boundary
            advance();
            if (!isEmpty() && isNewline(current())) {
                // Not a valid escape sequence. This is treated as the end of the CSS identifier.
                reader.rewindToMark();
                break;
            } else {
                reader.unmark();
                appendCssEscapeSequence(out);
            }
        } else {
            break;
        }
    }
    return out.toString();
}

private void appendCssEscapeSequence(StringBuilder out) {
    char c = consume();
    if (isEscapedChar(c)) {
        reader.unconsume();
        if (isHexDigit(c)) {
            String hexString = reader.consumeMatching(StringUtil::isHexDigit, 6);
            int codePoint;
            try {
                codePoint = Integer.parseInt(hexString, 16);
            } catch (NumberFormatException e) {
                out.append(Replacement);
                return;
            }
            if (isValidCodePoint(codePoint)) {
                out.appendCodePoint(codePoint);
            } else {
                out.append(Replacement);
            }
        } else {
            out.append(c);
        }
    } else {
        out.append(c);
    }
}