public static String escapeCssIdentifier(String in) {
    if (in.isEmpty()) {
        return in;
    }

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
            out.append(Replacement);
        } else if (c <= '\u001F' || c == '\u007F') {
            appendEscapedCodepoint(out, c);
        } else if (isCssIdentifierChar(c) || c >= 0x80) {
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

private static boolean isCssIdentifierChar(char c) {
    return c == Hyphen_Minus || c == '_' || StringUtil.isDigit(c) || StringUtil.isAsciiLetter(c);
}

public static String unescapeCssIdentifier(String in) {
    if (in.isEmpty()) {
        return in;
    }

    StringBuilder out = StringUtil.borrowBuilder();
    TokenQueue q = new TokenQueue(in);

    while (!q.isEmpty()) {
        char c = q.consume();
        if (c == Esc) {
            if (q.isEmpty()) {
                break;
            }
            char next = q.current();
            if (next == 'Q') {
                q.advance();
                while (!q.isEmpty()) {
                    c = q.consume();
                    if (c == 'E') {
                        break;
                    } else if (c == '\\') {
                        if (q.isEmpty()) {
                            break;
                        }
                        char nextChar = q.current();
                        if (nextChar == 'Q') {
                            q.advance();
                            continue;
                        } else if (nextChar == 'E') {
                            q.advance();
                            break;
                        }
                    } else {
                        out.append(c);
                    }
                }
            } else if (StringUtil.isHexDigit(next)) {
                String hexString = q.consumeMatching(StringUtil::isHexDigit, 6);
                int codePoint = Integer.parseInt(hexString, 16);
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

    q.close();
    return StringUtil.releaseBuilder(out);
}

private static boolean isValidCodePoint(int codePoint) {
    return codePoint != 0 && Character.isValidCodePoint(codePoint) && !Character.isSurrogate((char) codePoint);
}