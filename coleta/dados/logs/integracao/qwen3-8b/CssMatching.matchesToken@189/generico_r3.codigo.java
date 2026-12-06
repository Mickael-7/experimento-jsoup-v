public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.isEmpty()) {
        return false;
    }

    int tokensLength = tokens.length();
    int valueLength = value.length();

    if (tokensLength < valueLength) {
        return false;
    }

    boolean isUnicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    boolean isAsciiInsensitive = tokenCase == TokenCase.AsciiInsensitive;

    int start = 0;
    while (start < tokensLength) {
        // Skip whitespace
        while (start < tokensLength && StringUtil.isWhitespace(tokens.charAt(start))) {
            start++;
        }

        if (start >= tokensLength) {
            return false;
        }

        // Find end of current token
        int end = start;
        while (end < tokensLength && !StringUtil.isWhitespace(tokens.charAt(end))) {
            end++;
        }

        // Check if the current token matches the value
        if (end - start == valueLength) {
            if (isAsciiInsensitive) {
                return matchesAsciiRegion(tokens, start, value);
            } else if (isUnicodeInsensitive) {
                return value.equalsIgnoreCase(tokens.substring(start, end));
            } else {
                return tokens.regionMatches(start, value, 0, valueLength);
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