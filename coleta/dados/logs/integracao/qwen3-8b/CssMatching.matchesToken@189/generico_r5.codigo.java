    public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
        if (value.isEmpty()) {
            return false;
        }

        int tokenLength = tokens.length();
        int valueLength = value.length();

        if (tokenLength < valueLength) {
            return false;
        }

        if (tokenLength == valueLength) {
            return matchesSingleToken(tokens, value, tokenCase);
        }

        return matchesMultipleTokens(tokens, value, tokenCase);
    }

    private static boolean matchesSingleToken(String tokens, String value, TokenCase tokenCase) {
        for (int i = 0; i < valueLength; i++) {
            if (StringUtil.isWhitespace(tokens.charAt(i))) {
                return false;
            }
        }

        if (tokenCase == TokenCase.Sensitive) {
            return value.equals(tokens);
        } else if (tokenCase == TokenCase.UnicodeInsensitive) {
            return value.equalsIgnoreCase(tokens);
        } else {
            return matchesAsciiRegion(tokens, 0, value);
        }
    }

    private static boolean matchesMultipleTokens(String tokens, String value, TokenCase tokenCase) {
        int i = 0;
        int valueLength = value.length();

        while (i < tokens.length()) {
            i = skipWhitespace(tokens, i);
            if (i >= tokens.length()) {
                return false;
            }

            int start = i;
            i = findWhitespace(tokens, i);

            if (i - start == valueLength) {
                if (tokenCase == TokenCase.AsciiInsensitive) {
                    return matchesAsciiRegion(tokens, start, value);
                } else {
                    return tokens.regionMatches(tokenCase == TokenCase.UnicodeInsensitive, start, value, 0, valueLength);
                }
            }
        }

        return false;
    }

    private static boolean matchesAsciiRegion(String tokens, int start, String value) {
        for (int i = 0; i < valueLength; i++) {
            if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i))) {
                return false;
            }
        }
        return true;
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