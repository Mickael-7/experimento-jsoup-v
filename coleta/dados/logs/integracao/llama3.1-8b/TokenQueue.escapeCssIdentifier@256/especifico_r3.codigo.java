private String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            appendEscaped(out, Hyphen_Minus);
        } else {
            out.append(Hyphen_Minus);

            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                // If the character is the second character and is in the range [0-9] (U+0030 to U+0039) and the
                // first character is a "-" (U+002D), then the character escaped as code point.
                appendEscapedCodepoint(out, q.consume());
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        // Note: It's fine to iterate on chars because non-ASCII characters are never escaped. So surrogate pairs
        // are kept intact.
        char c = q.consume();
        if (c == Unicode_Null) {
            // If the character is NULL (U+0000), then the REPLACEMENT CHARACTER (U+FFFD).
            out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            // If the character is in the range [\1-\1f] (U+0001 to U+001F) or is U+007F, then the character
            // escaped as code point.
            appendEscapedCodepoint(out, c);
        } else if (isIdent(c)) {
            // If the character is not handled by one of the above rules and is greater than or equal to U+0080,
            // is "-" (U+002D) or "_" (U+005F), or is in one of the ranges [0-9] (U+0030 to U+0039),
            // [A-Z] (U+0041 to U+005A), or [a-z] (U+0061 to U+007A), then the character itself.
            out.append(c);
        } else {
            // Otherwise, the escaped character.
            appendEscaped(out, c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

private static void appendEscaped(StringBuilder out, char c) {
    out.append(Esc).append(c);
}

private static void appendEscapedCodepoint(StringBuilder out, char c) {
    out.append(Esc).append(Integer.toHexString(c)).append(' ');
}

private String escapeCssIdentifierInternal() {
    TokenQueue q = new TokenQueue(in);
    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            // If the character is NULL (U+0000), then the REPLACEMENT CHARACTER (U+FFFD).
            appendEscaped(q.out, Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            // If the character is in the range [\1-\1f] (U+0001 to U+001F) or is U+007F, then the character
            // escaped as code point.
            appendEscapedCodepoint(q.out, c);
        } else if (isIdent(c)) {
            // If the character is not handled by one of the above rules and is greater than or equal to U+0080,
            // is "-" (U+002D) or "_" (U+005F), or is in one of the ranges [0-9] (U+0030 to U+0039),
            // [A-Z] (U+0041 to U+005A), or [a-z] (U+0061 to U+007A), then the character itself.
            q.out.append(c);
        } else {
            // Otherwise, the escaped character.
            appendEscaped(q.out, c);
        }
    }
    q.close();
    return q.out.toString();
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

private String escapeCssIdentifierHelper() {
    StringBuilder out = new StringBuilder();
    TokenQueue q = new TokenQueue(in);
    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            out.append(Hyphen_Minus);
        } else {
            out.append(Hyphen_Minus);
            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                // If the character is the second character and is in the range [0-9] (U+0030 to U+0039) and the
                // first character is a "-" (U+002D), then the character escaped as code point.
                q.out.append(Esc).append(Integer.toHexString(q.consume())).append(' ');
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        q.out.append(Esc).append(Integer.toHexString(q.consume())).append(' ');
    }

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            // If the character is NULL (U+0000), then the REPLACEMENT CHARACTER (U+FFFD).
            q.out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            // If the character is in the range [\1-\1f] (U+0001 to U+001F) or is U+007F, then the character
            // escaped as code point.
            q.out.append(Esc).append(Integer.toHexString(c)).append(' ');
        } else if (isIdent(c)) {
            // If the character is not handled by one of the above rules and is greater than or equal to U+0080,
            // is "-" (U+002D) or "_" (U+005F), or is in one of the ranges [0-9] (U+0030 to U+0039),
            // [A-Z] (U+0041 to U+005A), or [a-z] (U+0061 to U+007A), then the character itself.
            q.out.append(c);
        } else {
            // Otherwise, the escaped character.
            q.out.append(Esc).append(c);
        }
    }
    return q.out.toString();
}

private String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    TokenQueue q = new TokenQueue(in);
    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            return appendEscaped(q.out, Hyphen_Minus);
        } else {
            q.out.append(Hyphen_Minus);
            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                // If the character is the second character and is in the range [0-9] (U+0030 to U+0039) and the
                // first character is a "-" (U+002D), then the character escaped as code point.
                return appendEscapedCodepoint(q.out, q.consume());
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        return appendEscapedCodepoint(q.out, q.consume());
    }

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            // If the character is NULL (U+0000), then the REPLACEMENT CHARACTER (U+FFFD).
            q.out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            // If the character is in the range [\1-\1f] (U+0001 to U+001F) or is U+007F, then the character
            // escaped as code point.
            q.out.append(Esc).append(Integer.toHexString