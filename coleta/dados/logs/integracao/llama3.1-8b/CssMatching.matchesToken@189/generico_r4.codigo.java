public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.isEmpty() || tokens.isEmpty()) return false;
    if (tokens.equals(value)) {
        if (tokenCase == TokenCase.Sensitive) return true;
        return tokenCase == TokenCase.UnicodeInsensitive ? value.equalsIgnoreCase(tokens) : matchesAsciiRegion(tokens, 0, value);
    }

    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    int tokensIndex = 0;
    while (tokensIndex < tokens.length()) {
        if (StringUtil.isWhitespace(tokens.charAt(tokensIndex))) {
            tokensIndex++;
            continue;
        }

        int start = tokensIndex;
        while (tokensIndex < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(tokensIndex))) {
            tokensIndex++;
        }

        if (tokensIndex - start == value.length()) {
            if (tokenCase == TokenCase.AsciiInsensitive) {
                return matchesAsciiRegion(tokens, start, value);
            } else {
                return tokens.regionMatches(unicodeInsensitive, start, value, 0, value.length());
            }
        }
    }

    return false;
}