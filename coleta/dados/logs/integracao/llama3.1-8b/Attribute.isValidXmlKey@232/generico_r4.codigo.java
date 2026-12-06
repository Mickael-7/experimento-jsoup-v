private static final Pattern xmlKeyReplace = Pattern.compile("[^-a-zA-Z0-9_:.]+");
private static final Pattern htmlKeyReplace = Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f \"'/=]+");

/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 *
 * @param key    the input key
 * @param syntax HTML or XML
 * @return a valid key for the output syntax
 */
public static String getValidKey(String key, Syntax syntax) {
    return getValidKeyImpl(key, syntax == Syntax.xml);
}

private static String getValidKeyImpl(String key, boolean isValidXml) {
    if (key.isEmpty()) return "_";
    if (isValidXml && !isValidXmlKey(key)) {
        key = xmlKeyReplace.matcher(key).replaceAll("_");
        if (!isValidXmlKeyStart(key.charAt(0)))
            key = StringUtil.concat('_', key);
    } else if (!isValidXml && !isValidHtmlKey(key)) {
        key = htmlKeyReplace.matcher(key).replaceAll("_");
    }
    return key;
}

/**
 * Check that the character can start an XML name.
 *
 * @param c character to check
 * @return true if the character is valid as an XML name start
 */
private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

/**
 * Check if the given string is a valid XML key.
 *
 * @param key string to check
 * @return true if the string is a valid XML key
 */
private static boolean isValidXmlKey(String key) {
    // =~ [a-zA-Z_:][-a-zA-Z0-9_:.]*
    final int length = key.length();
    if (length == 0) return false;
    char c = key.charAt(0);
    if (!isValidXmlKeyStart(c)) return false;
    for (int i = 1; i < length; i++) {
        c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.'))
            return false;
    }
    return true;
}

/**
 * Check if the given string is a valid HTML key.
 *
 * @param key string to check
 * @return true if the string is a valid HTML key
 */
private static boolean isValidHtmlKey(String key) {
    // =~ [\x00-\x1f\x7f-\x9f "'/=]+
    final int length = key.length();
    if (length == 0) return false;
    for (int i = 0; i < length; i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
    }
    return true;
}

/**
 * Checks if this attribute name is defined as a boolean attribute in HTML5.
 *
 * @param key string to check
 * @return true if the string is a boolean attribute
 */
public static boolean isBooleanAttribute(final String key) {
    return Arrays.binarySearch(booleanAttributes, Normalizer.asciiLowerCase(key)) >= 0;
}