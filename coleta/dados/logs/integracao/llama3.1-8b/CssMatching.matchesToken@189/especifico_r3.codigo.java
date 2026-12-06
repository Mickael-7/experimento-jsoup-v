private static boolean matchesTokenSimple(String tokens, String value, TokenCase tokenCase) {
    int len = tokens.length(), wantLen = value.length();
    if (wantLen == 0 || len < wantLen) return false;
    if (len == wantLen) {
        for (int i = 0; i < wantLen; i++) if (StringUtil.isWhitespace(value.charAt(i))) return false;
        return tokenCase == TokenCase.Sensitive ? value.equals(tokens) : value.equalsIgnoreCase(tokens);
    }
    return matchesTokenSimpleAscii(tokens, value, tokenCase);
}

private static boolean matchesTokenSimpleAscii(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) i++;
        int start = i;
        if (start == tokens.length()) return false;
        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) i++;
        if (i - start == value.length()) {
            return tokenCase == TokenCase.AsciiInsensitive ? matchesAsciiRegion(tokens, start, value) :
                tokens.regionMatches(unicodeInsensitive, start, value, 0, value.length());
        }
    }
    return false;
}

private static boolean matchesTokenSimpleAsciiRegion(String tokens, int start, String value) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i)))
            return false;
    }
    return true;
}

private static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (tokenCase == TokenCase.Sensitive) {
        return matchesTokenSimple(tokens, value, tokenCase);
    } else if (tokenCase == TokenCase.AsciiInsensitive) {
        return matchesTokenSimpleAscii(tokens, value, tokenCase);
    } else {
        return matchesTokenSimple(tokens, value, tokenCase) || matchesTokenSimpleAscii(tokens, value, tokenCase);
    }
}

public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (tokenCase == TokenCase.Sensitive) {
        return matchesTokenSimple(tokens, value, tokenCase);
    } else if (tokenCase == TokenCase.AsciiInsensitive) {
        return matchesTokenSimpleAscii(tokens, value, tokenCase);
    } else {
        return matchesTokenSimple(tokens, value, tokenCase) || matchesTokenSimpleAscii(tokens, value, tokenCase);
    }
}

private static boolean matchesTokenSimple(String tokens, String value, TokenCase tokenCase) {
    int len = tokens.length(), wantLen = value.length();
    if (wantLen == 0 || len < wantLen) return false;
    if (len == wantLen) {
        for (int i = 0; i < wantLen; i++) if (StringUtil.isWhitespace(value.charAt(i))) return false;
        return tokenCase == TokenCase.Sensitive ? value.equals(tokens) : value.equalsIgnoreCase(tokens);
    }
    return matchesTokenSimpleAscii(tokens, value, tokenCase);
}

private static boolean matchesTokenSimpleAscii(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) i++;
        int start = i;
        if (start == tokens.length()) return false;
        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) i++;
        if (i - start == value.length()) {
            return tokenCase == TokenCase.AsciiInsensitive ? matchesAsciiRegion(tokens, start, value) :
                tokens.regionMatches(unicodeInsensitive, start, value, 0, value.length());
        }
    }
    return false;
}

private static boolean matchesTokenSimpleAsciiRegion(String tokens, int start, String value) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i)))
            return false;
    }
    return true;
}

public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    switch (tokenCase) {
        case Sensitive:
            return matchesTokenSimple(tokens, value, tokenCase);
        case AsciiInsensitive:
            return matchesTokenSimpleAscii(tokens, value, tokenCase);
        case UnicodeInsensitive:
            return matchesTokenSimple(tokens, value, tokenCase) || matchesTokenSimpleAscii(tokens, value, tokenCase);
        default:
            throw new IllegalArgumentException("Unknown token case: " + tokenCase);
    }
}

private static boolean matchesTokenSimple(String tokens, String value, TokenCase tokenCase) {
    int len = tokens.length(), wantLen = value.length();
    if (wantLen == 0 || len < wantLen) return false;
    if (len == wantLen) {
        for (int i = 0; i < wantLen; i++) if (StringUtil.isWhitespace(value.charAt(i))) return false;
        return tokenCase == TokenCase.Sensitive ? value.equals(tokens) : value.equalsIgnoreCase(tokens);
    }
    return matchesTokenSimpleAscii(tokens, value, tokenCase);
}

private static boolean matchesTokenSimpleAscii(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) i++;
        int start = i;
        if (start == tokens.length()) return false;
        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) i++;
        if (i - start == value.length()) {
            return tokenCase == TokenCase.AsciiInsensitive ? matchesAsciiRegion(tokens, start, value) :
                tokens.regionMatches(unicodeInsensitive, start, value, 0, value.length());
        }
    }
    return false;
}

private static boolean matchesAsciiRegion(String tokens, int start, String value) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i)))
            return false;
    }
    return true;
}

public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    switch (tokenCase) {
        case Sensitive:
            return matchesTokenSimple(tokens, value, tokenCase);
        case AsciiInsensitive:
            return matchesTokenSimpleAscii(tokens, value, tokenCase);
        case UnicodeInsensitive:
            return matchesTokenSimple(tokens, value, tokenCase) || matchesTokenSimpleAscii(tokens, value, tokenCase);
        default:
            throw new IllegalArgumentException("Unknown token case: " + tokenCase);
    }
}

private static boolean matchesTokenSimple(String tokens, String value, TokenCase tokenCase) {
    int len = tokens.length(), wantLen = value.length();
    if (wantLen == 0 || len < wantLen) return false;
    if (len == wantLen) {
        for (int i = 0; i < wantLen; i++) if (StringUtil.isWhitespace(value.charAt(i))) return false;
        return tokenCase == TokenCase.Sensitive ? value.equals(tokens) : value.equalsIgnoreCase(tokens);
    }
    return matchesTokenSimpleAscii(tokens, value, tokenCase);
}

private static boolean matchesTokenSimpleAscii(String tokens, String value, TokenCase tokenCase) {
    boolean unicodeInsensitive = tokenCase == TokenCase.UnicodeInsensitive;
    for (int i = 0; i < tokens.length(); ) {
        while (i < tokens.length() && StringUtil.isWhitespace(tokens.charAt(i))) i++;
        int start = i;
        if (start == tokens.length()) return false;
        while (i < tokens.length() && !StringUtil.isWhitespace(tokens.charAt(i))) i++;
        if (i - start == value.length()) {
            return tokenCase == TokenCase.AsciiInsensitive ? matchesAsciiRegion(tokens, start, value) :
                tokens.regionMatches(unicodeInsensitive, start, value, 0, value.length());
        }
    }
    return false;
}

private static boolean matchesTokenSimpleAsciiRegion(String tokens, int start, String value) {
    for (int i = 0; i < value.length(); i++) {
        if (Normalizer.asciiLowerCase(tokens.charAt(start + i)) != Normalizer.asciiLowerCase(value.charAt(i)))
            return false;
    }
    return true;
}