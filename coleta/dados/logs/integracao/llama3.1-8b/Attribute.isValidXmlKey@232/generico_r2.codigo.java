/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 *
 * @param key    the input key
 * @param syntax HTML or XML
 * @return a valid key for the output syntax
 */
public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml) {
        key = getValidXmlKey(key);
    } else if (syntax == Syntax.html) {
        key = getValidHtmlKey(key);
    }
    return key;
}

/**
 * Get a valid key for XML output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 *
 * @param key the input key
 * @return a valid key for the XML output syntax
 */
private static String getValidXmlKey(String key) {
    return isValidXmlKey(key) ? key : xmlKeyReplace(key);
}

/**
 * Get a valid key for HTML output syntax. Invalid character runs are replaced with {@code _}.
 *
 * @param key the input key
 * @return a valid key for the HTML output syntax
 */
private static String getValidHtmlKey(String key) {
    return isValidHtmlKey(key) ? key : htmlKeyReplace(key);
}

/**
 * Get a valid XML key for the given string.
 *
 * @param key the input key
 * @return a valid XML key
 */
private static String xmlKeyReplace(String key) {
    return xmlKeyReplace.matcher(key).replaceAll("_");
}

/**
 * Get a valid HTML key for the given string.
 *
 * @param key the input key
 * @return a valid HTML key
 */
private static String htmlKeyReplace(String key) {
    return htmlKeyReplace.matcher(key).replaceAll("_");
}

/**
 * Check if the given string is a valid XML key.
 *
 * @param key the input key
 * @return true if the key is valid, false otherwise
 */
private static boolean isValidXmlKey(String key) {
    if (key.isEmpty()) return false;
    char c = key.charAt(0);
    if (!isValidXmlKeyStart(c)) return false;
    for (int i = 1; i < key.length(); i++) {
        c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.')) {
            return false;
        }
    }
    return true;
}

/**
 * Check if the given character can start an XML name.
 *
 * @param c the character to check
 * @return true if the character can start an XML name, false otherwise
 */
private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

/**
 * Check if the given string is a valid HTML key.
 *
 * @param key the input key
 * @return true if the key is valid, false otherwise
 */
private static boolean isValidHtmlKey(String key) {
    if (key.isEmpty()) return false;
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=') {
            return false;
        }
    }
    return true;
}

/**
 * Check if the given character can start an XML name.
 *
 * @param c the character to check
 * @return true if the character can start an XML name, false otherwise
 */
public static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

/**
 * Check if the given string is a valid XML key.
 *
 * @param key the input key
 * @return true if the key is valid, false otherwise
 */
public static boolean isValidXmlKey(String key) {
    if (key.isEmpty()) return false;
    char c = key.charAt(0);
    if (!isValidXmlKeyStart(c)) return false;
    for (int i = 1; i < key.length(); i++) {
        c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.')) {
            return false;
        }
    }
    return true;
}