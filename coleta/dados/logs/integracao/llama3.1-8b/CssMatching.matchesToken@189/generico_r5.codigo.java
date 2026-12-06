/**
 * Matches a complete token separated by ASCII whitespace.
 */
public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.isEmpty() || tokens.isEmpty() || tokens.length() < value.length()) {
        return false;
    }

    if (tokens.length() == value.length()) {
        return matchesWholeString(tokens, value, tokenCase);
    }

    return matchesTokenRegion(tokens, value, tokenCase);
}

/**
 * Matches a whole string token, considering the specified token case.
 */
private static boolean matchesWholeString(String tokens, String value, TokenCase tokenCase) {
    if (tokenCase == TokenCase.Sensitive) {
        return value.equals(tokens);
    }

    if (tokenCase == TokenCase.UnicodeInsensitive) {
        return value.equalsIgnoreCase(tokens);
    }

    return matchesAsciiRegion(tokens, 0, value);
}

/**
 * Matches a token region, considering the specified token case.
 */
private static boolean matchesTokenRegion(String tokens, String value, TokenCase tokenCase) {
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        int start = i;
        if (start == tokens.length()) {
            return false;
        }

        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) {
            i++;
        }

        if (i - start == value.length()) {
            return matchesTokenRegion(tokens, start, value, tokenCase);
        }
    }

    return false;
}

/**
 * Matches a token region ignoring ASCII case, without folding Unicode letters.
 */
private static boolean matchesTokenRegion(String tokens, int start, String value, TokenCase tokenCase) {
    for (int i = 0; i < value.length(); i++) {
        if (tokenCase == TokenCase.AsciiInsensitive) {
            if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i))) {
                return false;
            }
        } else {
            if (!tokens.regionMatches(start, value, i, value.length())) {
                return false;
            }
        }
    }

    return true;
}