private static String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        if (!consumeEscapedHyphen(q, out)) {
            // If the character is the first character and is a "-" (U+002D), and there is no second character, then
            // the escaped character.
            appendEscaped(out, Hyphen_Minus);
        }
    } else if (StringUtil.isDigit(firstChar)) {
        // If the character is the first character and is in the range [0-9] (U+0030 to U+0039), then the character
        // escaped as code point.
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            // If the character is NULL (U+0000), then the REPLACEMENT CHARACTER (U+FFFD).
            appendEscaped(out, Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            // If the character is in the range [\1-\1f] (U+0001 to U+001F) or is U+007F, then the character
            // escaped as code point.
            appendEscapedCodepoint(out, c);
        } else if (isIdent(c)) {
            // If the character is not handled by one of the above rules and is greater than or equal to U+0080,
            // is "-" (U+002D) or "_" (U+005F), or is in one of the ranges [0-9] (U+0030 to U+0039),
            // [A-Z] (U+0041 to U+005A), or [a-z] (U+0061 to U+007A), then the character itself.
            appendChar(out, c);
        } else {
            // Otherwise, the escaped character.
            appendEscaped(out, c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

private static boolean consumeEscapedHyphen(TokenQueue q, StringBuilder out) {
    if (q.matchesAny(Hyphen_Minus, Esc)) {
        if (q.matches(Hyphen_Minus)) {
            appendEscaped(out, Hyphen_Minus);
        } else if (q.matches(Esc)) {
            char c = q.consume();
            if (c == Hyphen_Minus) {
                appendEscaped(out, c);
            } else {
                out.append(c);
            }
        }
        return true;
    }
    return false;
}

private static void appendChar(StringBuilder out, char c) {
    out.append(c);
}

private static void appendEscapedCodepoint(StringBuilder out, char c) {
    out.append(Esc).append(Integer.toHexString(c)).append(' ');
}

private static void appendEscaped(StringBuilder out, char c) {
    out.append(Esc).append(c);
}