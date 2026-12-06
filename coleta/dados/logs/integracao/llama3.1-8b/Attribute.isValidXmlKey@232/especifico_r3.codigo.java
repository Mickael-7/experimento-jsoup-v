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
    Validate.notNull(key);
    Validate.notNull(syntax);

    if (syntax == Syntax.xml && !isValidXmlKey(key)) {
        return replaceInvalidXmlKeyChars(key);
    } else if (syntax == Syntax.html && !isValidHtmlKey(key)) {
        return replaceInvalidHtmlKeyChars(key);
    } else {
        return key;
    }
}

private static String replaceInvalidXmlKeyChars(String key) {
    return xmlKeyReplace.matcher(key).replaceAll("_");
}

private static String replaceInvalidHtmlKeyChars(String key) {
    return htmlKeyReplace.matcher(key).replaceAll("_");
}

private static String prefixInvalidXmlKey(String key) {
    if (!isValidXmlKeyStart(key.charAt(0))) {
        return StringUtil.concat('_', key);
    } else {
        return key;
    }
}

private static boolean isValidXmlKey(String key) {
    final int length = key.length();
    if (length == 0) return false;
    char c = key.charAt(0);
    if (!isValidXmlKeyStart(c)) return false;
    for (int i = 1; i < length; i++) {
        c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.')) {
            return false;
        }
    }
    return true;
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

private static boolean isValidHtmlKey(String key) {
    final int length = key.length();
    if (length == 0) return false;
    for (int i = 0; i < length; i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=') {
            return false;
        }
    }
    return true;
}

private static String replaceInvalidXmlKeyChars(String key) {
    return xmlKeyReplace.matcher(key).replaceAll("_");
}

private static String replaceInvalidHtmlKeyChars(String key) {
    return htmlKeyReplace.matcher(key).replaceAll("_");
}

private static String prefixInvalidXmlKey(String key) {
    if (!isValidXmlKeyStart(key.charAt(0))) {
        return StringUtil.concat('_', key);
    } else {
        return key;
    }
}