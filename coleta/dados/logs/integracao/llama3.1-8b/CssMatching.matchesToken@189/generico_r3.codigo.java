public static boolean matchesToken(String tokens, String value, TokenCase tokenCase) {
    if (value.isEmpty()) return false;
    if (tokens.isEmpty()) return false;

    if (tokenCase == TokenCase.Sensitive) {
        return value.equals(tokens);
    }

    if (tokenCase == TokenCase.AsciiInsensitive) {
        return matchesAsciiRegion(tokens, value);
    }

    return matchesUnicodeRegion(tokens, value);
}

private static boolean matchesAsciiRegion(String tokens, String value) {
    for (int i = 0; i < value.length(); i++) {
        if (asciiLowerCase(tokens.charAt(i)) != asciiLowerCase(value.charAt(i))) {
            return false;
        }
    }
    return true;
}

private static boolean matchesUnicodeRegion(String tokens, String value) {
    return tokens.equalsIgnoreCase(value);
}