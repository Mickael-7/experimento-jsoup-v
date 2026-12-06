private static String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            appendEscaped(out, Hyphen_Minus);
        } else {
            out.append(Hyphen_Minus);

            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                appendEscapedCodepoint(out, q.consume());
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            appendReplacement(out, Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            appendEscapedCodepoint(out, c);
        } else if (isIdent(c)) {
            out.append(c);
        } else {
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

private static void appendReplacement(StringBuilder out, char c) {
    out.append(c == Unicode_Null ? Replacement : c);
}

private static final char[] CssIdentifierChars = {'-', '_'};

private static boolean isIdent(char c) {
    return c == Hyphen_Minus || StringUtil.isDigit(c) || isIdentStart(c);
}

private static boolean isIdentStart(char c) {
    return c == '_' || StringUtil.isAsciiLetter(c) || isNonAscii(c);
}

private static boolean isNonAscii(char c) {
    return c >= '\u0080';
}