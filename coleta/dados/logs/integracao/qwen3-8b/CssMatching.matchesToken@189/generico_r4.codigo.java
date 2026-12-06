    public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
        int len = tokens.length(), wantLen = value.length();
        if (wantLen == 0 || len < wantLen) return false;

        if (len == wantLen) {
            // Check if the entire string is a single token
            if (hasWhitespace(value)) return false;
            return compareTokens(tokens, value, tokenCase);
        }

        int start = 0;
        while (start < len) {
            start = skipWhitespace(tokens, start);
            if (start == len) return false;

            int end = findWhitespace(tokens, start);
            if (end - start == wantLen) {
                if (compareTokens(tokens, value, tokenCase)) return true;
            }
            start = end;
        }
        return false;
    }

    private static boolean hasWhitespace(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (StringUtil.isWhitespace(value.charAt(i))) return true;
        }
        return false;
    }

    private static int skipWhitespace(String tokens, int start) {
        while (start < tokens.length() && StringUtil.isWhitespace(tokens.charAt(start))) {
            start++;
        }
        return start;
    }

    private static int findWhitespace(String tokens, int start) {
        while (start < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(start))) {
            start++;
        }
        return start;
    }

    private static boolean compareTokens(String tokens, String value, TokenCase tokenCase) {
        switch (tokenCase) {
            case Sensitive:
                return tokens.equals(value);
            case AsciiInsensitive:
                return asciiLowerCase(tokens).equals(asciiLowerCase(value));
            case UnicodeInsensitive:
                return value.equalsIgnoreCase(tokens);
            default:
                throw new IllegalArgumentException("Unsupported token case: " + tokenCase);
        }
    }