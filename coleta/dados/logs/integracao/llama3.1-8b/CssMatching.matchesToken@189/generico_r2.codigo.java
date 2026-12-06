/**
 * Matches a complete token separated by ASCII whitespace.
 */
public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.isEmpty()) return false;
    String[] tokenArray = tokens.split("\\s+");
    return matchesTokenArray(tokenArray, value, tokenCase);
}

private static boolean matchesTokenArray(String[] tokens, String value, TokenCase tokenCase) {
    if (value.length() == 0) return false;
    if (tokens.length == 1 && value.length() == tokens[0].length()) {
        if (tokenCase == TokenCase.Sensitive) return value.equals(tokens[0]);
        if (tokenCase == TokenCase.UnicodeInsensitive) return value.equalsIgnoreCase(tokens[0]);
        return matchesAsciiRegion(tokens[0], 0, value);
    }

    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length; i++) {
        if (tokens[i].isEmpty()) continue;
        if (i == tokens.length - 1 && tokens[i].length() == value.length()) {
            if (tokenCase == TokenCase.AsciiInsensitive) return matchesAsciiRegion(tokens[i], 0, value);
            return tokens[i].regionMatches(unicodeInsensitive, 0, value, 0, value.length());
        }
        if (value.startsWith(tokens[i])) {
            if (i == tokens.length - 1) return true;
            if (i + 1 == tokens.length) return false;
            if (value.length() >= tokens[i + 1].length() && value.startsWith(tokens[i + 1])) {
                if (tokenCase == TokenCase.AsciiInsensitive) return matchesAsciiRegion(tokens[i + 1], 0, value.substring(tokens[i].length()));
                return tokens[i + 1].regionMatches(unicodeInsensitive, 0, value.substring(tokens[i].length()), 0, value.length() - tokens[i].length());
            }
            return false;
        }
    }
    return false;
}

/**
 * Compares a token region ignoring ASCII case, without folding Unicode letters.
 */
private static boolean matchesAsciiRegion(String token, int start, String value) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(token.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i)))
            return false;
    }
    return true;
}