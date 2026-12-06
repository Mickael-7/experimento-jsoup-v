/**
 * Matches a complete token separated by ASCII whitespace.
 */
public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    return matchesTokenWithAsciiRegion(tokens, value, tokenCase) ||
           matchesTokenWithUnicodeInsensitive(tokens, value, tokenCase);
}

private static boolean matchesTokenWithAsciiRegion(String tokens, String value, TokenCase tokenCase) {
    return matchesTokenUsingRegionMatches(tokens, value, tokenCase == TokenCase.Sensitive);
}

private static boolean matchesTokenWithUnicodeInsensitive(String tokens, String value, boolean ignoreCase) {
    return matchesTokenUsingRegionMatches(tokens, value, ignoreCase);
}

private static boolean matchesTokenUsingRegionMatches(String tokens, String value, boolean ignoreCase) {
    int len = tokens.length(), wantLen = value.length();
    if (wantLen == 0 || len < wantLen) return false;
    if (len == wantLen) {
        // the whole-string shortcut must still require a single token
        for (int i = 0; i < wantLen; i++) if (StringUtil.isWhitespace(value.charAt(i))) return false;
        if (ignoreCase) return value.equalsIgnoreCase(tokens);
        return value.equals(tokens);
    }

    for (int i = 0; i < len; ) {
        while (i < len && StringUtil.isWhitespace(tokens.charAt(i))) i++;
        int start = i;
        if (start == len) return false;
        while (i < len && !StringUtil.isWhitespace(tokens.charAt(i))) i++;
        if (i - start == wantLen) {
            return tokens.regionMatches(ignoreCase, start, value, 0, wantLen);
        }
    }
    return false;
}

/**
 * Matches a complete token separated by ASCII whitespace using region matches.
 */
private static boolean matchesTokenUsingRegionMatches(String tokens, String value, boolean ignoreCase) {
    // ...
}

/**
 * Matches a complete token separated by ASCII whitespace with ASCII region matches.
 */
private static boolean matchesTokenWithAsciiRegion(String tokens, String value, TokenCase tokenCase) {
    // ...
}

/**
 * Matches a complete token separated by ASCII whitespace with unicode insensitive.
 */
private static boolean matchesTokenWithUnicodeInsensitive(String tokens, String value, TokenCase tokenCase) {
    // ...
}