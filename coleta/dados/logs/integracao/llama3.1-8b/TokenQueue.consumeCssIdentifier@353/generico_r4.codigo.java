/**
 * Consume a CSS identifier (ID or class) off the queue.
 * <p>Note: For backwards compatibility this method supports improperly formatted CSS identifiers, e.g. {@code 1} instead
 * of {@code \31}.</p>

 * @return The unescaped identifier.
 * @throws IllegalArgumentException if an invalid escape sequence was found. Afterward, the state of the TokenQueue
 * is undefined.
 * @see <a href="https://www.w3.org/TR/css-syntax-3/#consume-name">CSS Syntax Module Level 3, Consume an ident sequence</a>
 * @see <a href="https://www.w3.org/TR/css-syntax-3/#typedef-ident-token">CSS Syntax Module Level 3, ident-token</a>
 */
public String consumeCssIdentifier() {
    if (isEmpty()) {
        throw new IllegalArgumentException("CSS identifier expected, but end of input found");
    }

    // Fast path for CSS identifiers that don't contain escape sequences.
    String identifier = consumeCssIdentifierFastPath();
    if (!identifier.isEmpty()) {
        // If we didn't end on an Esc, we consumed the whole identifier
        return identifier;
    }

    // An escape sequence was found. Use a StringBuilder to store the decoded CSS identifier.
    StringBuilder out = StringUtil.borrowBuilder();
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
    return StringUtil.releaseBuilder(out);
}

private String consumeCssIdentifierFastPath() {
    char firstChar = current();
    if (firstChar == Hyphen_Minus) {
        advance();
        if (isEmpty()) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            return String.valueOf(Hyphen_Minus);
        } else {
            char secondChar = current();
            if (StringUtil.isDigit(secondChar)) {
                // If the character is the second character and is in the range [0-9] (U+0030 to U+0039) and the
                // first character is a "-" (U+002D), then the character escaped as code point.
                return String.valueOf(secondChar);
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        return String.valueOf(firstChar);
    }
    return consumeCssIdentifierSlowPath();
}

private String consumeCssIdentifierSlowPath() {
    return consumeCssIdentifierSlowPathHelper();
}

private String consumeCssIdentifierSlowPathHelper() {
    StringBuilder out = StringUtil.borrowBuilder();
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
    return StringUtil.releaseBuilder(out);
}