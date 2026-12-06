public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.length() == 0 || tokens.length() < value.length()) return false;
    int len = tokens.length();
    if (len == value.length()) {
        if (tokenCase == TokenCase.Sensitive) return value.equals(tokens);
        if (tokenCase == TokenCase.UnicodeInsensitive) return value.equalsIgnoreCase(tokens);
        return matchesAsciiRegion(tokens, 0, value);
    }

    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    int i = 0;
    while (i < len && StringUtil.isWhitespace(tokens.charAt(i))) i++;
    int start = i;
    if (start == len) return false;
    while (i < len && !StringUtil.isWhitespace(tokens.charAt(i))) i++;
    if (i - start == value.length()) {
        boolean matches = tokenCase == TokenCase.AsciiInsensitive ? matchesAsciiRegion(tokens, start, value) :
            tokens.regionMatches(unicodeInsensitive, start, value, 0, value.length());
        if (matches) return true;
    }
    return false;
}

private static boolean matchesTokenRegion(String tokens, int start, String value, TokenCase tokenCase) {
    if (tokenCase == TokenCase.Sensitive) return tokens.regionMatches(false, start, value, 0, value.length());
    if (tokenCase == TokenCase.UnicodeInsensitive) return tokens.regionMatches(true, start, value, 0, value.length());
    return matchesAsciiRegion(tokens, start, value);
}

private static boolean isTokenWhitespace(String tokens, int index) {
    return index < tokens.length() && StringUtil.isWhitespace(tokens.charAt(index));
}

private static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    return matchesToken(tokens, value, tokenCase);
}

private static boolean matchesTokenWithIndex(String tokens, int i, String value, TokenCase tokenCase) {
    if (i == tokens.length()) return false;
    if (isTokenWhitespace(tokens, i)) return matchesTokenWithIndex(tokens, i + 1, value, tokenCase);
    int start = i;
    while (i < tokens.length() && !isTokenWhitespace(tokens, i)) i++;
    if (i - start == value.length()) {
        return matchesTokenRegion(tokens, start, value, tokenCase);
    }
    return false;
}

public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.length() == 0 || tokens.length() < value.length()) return false;
    if (tokens.length() == value.length()) {
        if (tokenCase == TokenCase.Sensitive) return value.equals(tokens);
        if (tokenCase == TokenCase.UnicodeInsensitive) return value.equalsIgnoreCase(tokens);
        return matchesAsciiRegion(tokens, 0, value);
    }

    if (tokenCase == TokenCase.Sensitive) {
        for (int i = 0; i < tokens.length(); i++) {
            if (i + value.length() > tokens.length()) return false;
            if (!value.equals(tokens.substring(i, i + value.length()))) return false;
        }
        return true;
    }

    if (tokenCase == TokenCase.UnicodeInsensitive) {
        for (int i = 0; i < tokens.length(); i++) {
            if (i + value.length() > tokens.length()) return false;
            if (!value.equalsIgnoreCase(tokens.substring(i, i + value.length()))) return false;
        }
        return true;
    }

    return matchesTokenWithIndex(tokens, 0, value, tokenCase);
}

public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.isEmpty() || tokens.length() < value.length()) return false;
    if (tokens.length() == value.length()) {
        return switch (tokenCase) {
            case Sensitive -> value.equals(tokens);
            case UnicodeInsensitive -> value.equalsIgnoreCase(tokens);
            case AsciiInsensitive -> matchesAsciiRegion(tokens, 0, value);
        };
    }
    return switch (tokenCase) {
        case Sensitive -> matchesTokenWithIndex(tokens, 0, value, tokenCase);
        case UnicodeInsensitive -> matchesTokenWithIndex(tokens, 0, value, tokenCase);
        case AsciiInsensitive -> matchesTokenWithIndex(tokens, 0, value, tokenCase);
    };
}

private static boolean matchesTokenWithIndex(String tokens, int i, String value, TokenCase tokenCase) {
    if (i == tokens.length()) return false;
    if (isTokenWhitespace(tokens, i)) return matchesTokenWithIndex(tokens, i + 1, value, tokenCase);
    int start = i;
    while (i < tokens.length() && !isTokenWhitespace(tokens, i)) i++;
    return switch (tokenCase) {
        case Sensitive -> tokens.regionMatches(false, start, value, 0, value.length());
        case UnicodeInsensitive -> tokens.regionMatches(true, start, value, 0, value.length());
        case AsciiInsensitive -> matchesAsciiRegion(tokens, start, value);
    };
}