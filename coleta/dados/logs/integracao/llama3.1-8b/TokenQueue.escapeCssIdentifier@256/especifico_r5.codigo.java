private static String escapeCssHyphenMinus(StringBuilder out, char firstChar) {
    if (firstChar == Hyphen_Minus) {
        out.append(Hyphen_Minus);
        if (!isEmpty() && StringUtil.isDigit(current())) {
            appendEscapedCodepoint(out, consume());
        }
    }
}

private static String escapeCssDigit(StringBuilder out, char firstChar) {
    if (StringUtil.isDigit(firstChar)) {
        appendEscapedCodepoint(out, consume());
    }
}

private static String escapeCssNull(StringBuilder out, char c) {
    if (c == Unicode_Null) {
        out.append(Replacement);
    }
}

private static String escapeCssLowSurrogates(StringBuilder out, char c) {
    if (c <= '\u001F' || c == '\u007F') {
        appendEscapedCodepoint(out, c);
    }
}

private static String escapeCssNonAsciiIdentifier(StringBuilder out, char c) {
    if (isIdent(c)) {
        out.append(c);
    } else {
        appendEscaped(out, c);
    }
}

private static String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    escapeCssHyphenMinus(out, firstChar);
    escapeCssDigit(out, firstChar);

    while (!q.isEmpty()) {
        char c = q.consume();
        escapeCssNull(out, c);
        escapeCssLowSurrogates(out, c);
        escapeCssNonAsciiIdentifier(out, c);
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}