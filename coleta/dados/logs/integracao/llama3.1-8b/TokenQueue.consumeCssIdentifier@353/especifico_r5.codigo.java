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
                consumeEscapedCssIdentifier(out);
            }
        } else {
            break;
        }
    }
    return StringUtil.releaseBuilder(out);
}

private void consumeEscapedCssIdentifier(StringBuilder out) {
    while (!isEmpty()) {
        char c = current();
        if (c == Esc) {
            advance();
            if (!isEmpty()) {
                out.append(consume());
            }
        } else if (isCssIdentifierChar(c)) {
            out.append(c);
            advance();
        } else {
            break;
        }
    }
}

private boolean isCssIdentifierChar(char c) {
    return isIdent(c) || reader.matchesAny(CssIdentifierChars);
}

private static final char[] CssIdentifierChars = {'-', '_'};