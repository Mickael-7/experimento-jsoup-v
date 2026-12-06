    /**
     * Escapes a CSS identifier (such as a tag, ID, or class) to ensure it is valid in a selector.
     * 
     * @param in the input string to escape
     * @return the escaped string
     */
    public static String escapeCssIdentifier(String in) {
        if (in.isEmpty()) {
            return in;
        }

        StringBuilder out = StringUtil.borrowBuilder();
        TokenQueue q = new TokenQueue(in);

        char firstChar = q.current();
        if (firstChar == Hyphen_Minus) {
            handleHyphenFirst(q, out);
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

    private static void handleHyphenFirst(TokenQueue q, StringBuilder out) {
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
    }

    private static void appendEscaped(StringBuilder out, char c) {
        out.append(Esc).append(c);
    }

    private static void appendEscapedCodepoint(StringBuilder out, char c) {
        out.append(Esc).append(Integer.toHexString(c)).append(' ');
    }