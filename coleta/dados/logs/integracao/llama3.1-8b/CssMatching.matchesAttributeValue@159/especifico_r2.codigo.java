/**
 * Matches an attribute value, optionally ignoring ASCII case.
 */
public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator, boolean ignoreCase) {
    if (operator == AttributeOperator.NotEquals)
        return !matchesAttributeValue(actual, value, AttributeOperator.Equals, ignoreCase);
    if (actual == null) return false;
    if (ignoreCase) {
        actual = asciiLowerCase(actual);
        value = asciiLowerCase(value);
    }
    return match(operator, actual, value);
}

private static boolean match(AttributeOperator operator, @Nullable String actual, String value) {
    switch (operator) {
        case Equals:
            return actual.equals(value);
        case StartsWith:
            return !value.isEmpty() && actual.startsWith(value);
        case EndsWith:
            return !value.isEmpty() && actual.endsWith(value);
        case Contains:
            return !value.isEmpty() && actual.contains(value);
        case DashMatch:
            return actual.equals(value) || actual.startsWith(value + "-");
        case ContainsToken:
            return matchesToken(actual, value, TokenCase.Sensitive);
        default:
            throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    }
}

/**
 * Compares two strings ignoring ASCII case.
 */
private static boolean equalsIgnoreAsciiCase(String s1, String s2) {
    return asciiLowerCase(s1).equals(asciiLowerCase(s2));
}

/**
 * Compares a token region ignoring ASCII case, without folding Unicode letters.
 */
private static boolean matchesAsciiRegion(String tokens, int start, String value) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i)))
            return false;
    }
    return true;
}

/**
 * Matches a complete token separated by ASCII whitespace.
 */
private static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    int len = tokens.length(), wantLen = value.length();
    if (wantLen == 0 || len < wantLen) return false;
    if (len == wantLen) {
        // the whole-string shortcut must still require a single token
        for (int i = 0; i < wantLen; i++) if (StringUtil.isWhitespace(value.charAt(i))) return false;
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
        if (i - start == wantLen) {
            boolean matches = tokenCase == TokenCase.AsciiInsensitive ? matchesAsciiRegion(tokens, start, value) :
                tokens.regionMatches(unicodeInsensitive, start, value, 0, wantLen);
            if (matches) return true;
        }
    }
    return false;
}