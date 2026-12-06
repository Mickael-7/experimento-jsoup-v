    /**
     Matches a complete token separated by ASCII whitespace.
     */
    public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
        if (value.isEmpty()) {
            return false;
        }

        int tokensLength = tokens.length();
        int valueLength = value.length();

        if (tokensLength < valueLength) {
            return false;
        }

        if (tokensLength == valueLength) {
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

        switch (tokenCase) {
            case Sensitive:
                return value.equals(tokens);
            case UnicodeInsensitive:
                return value.equalsIgnoreCase(tokens);
            case AsciiInsensitive:
                return matchesAsciiRegion(tokens, 0, value);
            default:
                throw new IllegalArgumentException("Unknown token case: " + tokenCase);
        }
    }

    private static boolean matchesMultipleTokens(String tokens, String value, TokenCase tokenCase) {
        int currentIndex = 0;
        int valueLength = value.length();

        while (currentIndex < tokensLength) {
            currentIndex = skipWhitespace(tokens, currentIndex);

            if (currentIndex >= tokensLength) {
                return false;
            }

            int tokenStart = currentIndex;
            currentIndex = findWhitespace(tokens, currentIndex);

            if (currentIndex - tokenStart == valueLength) {
                boolean matches = tokenCase == TokenCase.AsciiInsensitive
                        ? matchesAsciiRegion(tokens, tokenStart, value)
                        : tokens.regionMatches(tokenCase == TokenCase.UnicodeInsensitive, tokenStart, value, 0, valueLength);

                if (matches) {
                    return true;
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