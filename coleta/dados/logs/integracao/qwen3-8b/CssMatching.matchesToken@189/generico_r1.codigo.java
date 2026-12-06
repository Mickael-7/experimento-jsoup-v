    public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
        if (value.isEmpty()) {
            return false;
        }

        int tokensLength = tokens.length();
        int valueLength = value.length();

        if (tokensLength < valueLength) {
            return false;
        }

        boolean isAsciiInsensitive = tokenCase == TokenCase.AsciiInsensitive;
        boolean isUnicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;

        int start = 0;
        while (start < tokensLength) {
            // Skip whitespace
            while (start < tokensLength && StringUtil.isWhitespace(tokens.charAt(start))) {
                start++;
            }

            if (start >= tokensLength) {
                return false;
            }

            int end = start;
            while (end < tokensLength && !StringUtil.isWhitespace(tokens.charAt(end))) {
                end++;
            }

            // Extract the token
            String token = tokens.substring(start, end);

            if (token.length() == valueLength) {
                if (isAsciiInsensitive) {
                    return matchesAsciiRegion(tokens, start, value);
                } else if (isUnicodeInsensitive) {
                    return value.equalsIgnoreCase(token);
                } else {
                    return token.equals(value);
                }
            }

            start = end;
        }

        return false;
    }

    private static boolean matchesAsciiRegion(String tokens, int start, String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }