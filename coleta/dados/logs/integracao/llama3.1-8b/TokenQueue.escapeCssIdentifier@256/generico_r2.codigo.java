private static String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Hyphen_Minus) {
            if (q.isEmpty()) {
                appendEscaped(out, c);
            } else {
                out.append(c);
                char secondChar = q.current();
                if (StringUtil.isDigit(secondChar)) {
                    appendEscapedCodepoint(out, q.consume());
                }
            }
        } else if (StringUtil.isDigit(c)) {
            appendEscapedCodepoint(out, c);
        } else if (c == Unicode_Null) {
            out.append(Replacement);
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

private static boolean isIdent(char c) {
    return c == Hyphen_Minus || StringUtil.isDigit(c) || isIdentStart(c);
}

private static boolean isIdentStart(char c) {
    return c == '_' || StringUtil.isAsciiLetter(c) || isNonAscii(c);
}

private static boolean isNonAscii(char c) {
    return c >= '\u0080';
}