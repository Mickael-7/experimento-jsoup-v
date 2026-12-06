/**
 * Check that the string is a valid key for HTML.
 */
private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKeyNoPattern(key) && isValidHtmlKeyNoAsciiWhitespace(key);
}

/**
 * Check that the string is a valid key for HTML, without using the Pattern API.
 */
private static boolean isValidHtmlKeyNoPattern(String key) {
    if (key.isEmpty()) return false;
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
    }
    return true;
}

/**
 * Check that the string is a valid key for HTML, without ASCII whitespace.
 */
private static boolean isValidHtmlKeyNoAsciiWhitespace(String key) {
    return isValidHtmlKeyNoAsciiWhitespaceNoTrim(key) && !key.trim().isEmpty();
}

/**
 * Check that the string is a valid key for HTML, without ASCII whitespace and without trimming.
 */
private static boolean isValidHtmlKeyNoAsciiWhitespaceNoTrim(String key) {
    if (key.isEmpty()) return false;
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
    }
    return true;
}