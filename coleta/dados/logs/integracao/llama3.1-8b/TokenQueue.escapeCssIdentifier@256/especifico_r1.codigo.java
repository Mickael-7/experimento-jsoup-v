private String appendEscapedCodepoint(StringBuilder out, char c) {
    out.append(Esc).append(Integer.toHexString(c)).append(' ');
}

private String appendEscaped(StringBuilder out, char c) {
    out.append(Esc).append(c);
}

private boolean appendEscapedCssIdentifier(StringBuilder out, char c) {
    return isIdent(c) || StringUtil.isDigit(c) || c == Hyphen_Minus || c == '_';
}

private boolean appendEscapedCodepoint(StringBuilder out, char c) {
    return c <= '\u001F' || c == '\u007F';
}

private String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            appendEscaped(out, firstChar);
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
            appendEscaped(out, Replacement);
        } else if (appendEscapedCodepoint(out, c)) {
            appendEscapedCodepoint(out, c);
        } else if (appendEscapedCssIdentifier(out, c)) {
            appendEscaped(out, c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

private boolean appendEscapedCssIdentifier(StringBuilder out, char c) {
    return isIdent(c) || StringUtil.isDigit(c) || c == Hyphen_Minus || c == '_';
}

private boolean appendEscapedCodepoint(StringBuilder out, char c) {
    return c <= '\u001F' || c == '\u007F';
}