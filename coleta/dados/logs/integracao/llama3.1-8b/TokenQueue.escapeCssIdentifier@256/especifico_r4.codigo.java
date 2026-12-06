private String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        appendEscaped(out, Hyphen_Minus);
        q.advance();
        if (q.isEmpty()) return StringUtil.releaseBuilder(out);

        char secondChar = q.current();
        if (StringUtil.isDigit(secondChar)) {
            appendEscapedCodepoint(out, q.consume());
        }
    } else if (StringUtil.isDigit(firstChar)) {
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            out.append(Replacement);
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

private void appendEscaped(StringBuilder out, char c) {
    out.append(Esc).append(c);
}

private void appendEscapedCodepoint(StringBuilder out, char c) {
    out.append(Esc).append(Integer.toHexString(c)).append(' ');
}

private String escapeCssIdentifierHelper(String in, boolean firstCharEscaped, boolean secondCharEscaped) {
    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            appendEscapedCodepoint(out, c);
        } else if (firstCharEscaped) {
            out.append(c);
            firstCharEscaped = false;
        } else if (secondCharEscaped) {
            out.append(c);
            secondCharEscaped = false;
        } else if (isIdent(c)) {
            out.append(c);
        } else {
            appendEscaped(out, c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

private String escapeCssIdentifierPart(String in) {
    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        q.advance();
        if (q.isEmpty()) {
            appendEscaped(out, Hyphen_Minus);
        } else {
            char secondChar = q.current();
            if (StringUtil.isDigit(secondChar)) {
                appendEscapedCodepoint(out, q.consume());
            } else {
                appendEscaped(out, Hyphen_Minus);
            }
        }
    } else if (StringUtil.isDigit(firstChar)) {
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            appendEscapedCodepoint(out, c);
        } else {
            out.append(c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

private String escapeCssIdentifierHelper2(String in, boolean firstCharEscaped, boolean secondCharEscaped) {
    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            appendEscapedCodepoint(out, c);
        } else if (firstCharEscaped) {
            out.append(c);
            firstCharEscaped = false;
        } else if (secondCharEscaped) {
            out.append(c);
            secondCharEscaped = false;
        } else {
            out.append(c);
        }
    }

    q.close();
    return StringUtil.releaseBuilder(out);
}

public static String escapeCssIdentifier(String in) {
    if (in.isEmpty()) return in;

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    char firstChar = q.current();
    if (firstChar == Hyphen_Minus) {
        appendEscaped(out, Hyphen_Minus);
        q.advance();
        if (q.isEmpty()) return StringUtil.releaseBuilder(out);

        char secondChar = q.current();
        if (StringUtil.isDigit(secondChar)) {
            appendEscapedCodepoint(out, q.consume());
        }
    } else if (StringUtil.isDigit(firstChar)) {
        appendEscapedCodepoint(out, q.consume());
    }

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Unicode_Null) {
            out.append(Replacement);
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