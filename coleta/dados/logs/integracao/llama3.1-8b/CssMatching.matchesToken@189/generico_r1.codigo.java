public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    int len = tokens.length();
    if (len == 0 || value.length() == 0) return false;

    if (len == value.length()) {
        if (tokenCase == TokenCase.Sensitive) return value.equals(tokens);
        if (tokenCase == TokenCase.UnicodeInsensitive) return value.equalsIgnoreCase(tokens);
        return matchesAsciiRegion(tokens, 0, value);
    }

    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < len; ) {
        while (i < len && StringUtil.isWhitespace(tokens.charAt(i))) i++;
        int start = i;
        if (start == len) return false;
        while (i < len && !StringUtil.isWhitespace(tokens.charAt(i))) i++;
        if (i - start == value.length()) {
            if (tokenCase == TokenCase.AsciiInsensitive) {
                if (matchesAsciiRegion(tokens, start, value)) return true;
            } else {
                if (tokens.regionMatches(unicodeInsensitive, start, value, 0, value.length())) return true;
            }
        }
    }
    return false;
}