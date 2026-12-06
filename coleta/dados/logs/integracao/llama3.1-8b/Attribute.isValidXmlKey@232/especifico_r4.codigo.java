/**
 * Checks that the character can start an XML name
 */
private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

/**
 * Checks that the key is a valid XML key
 */
private static boolean isValidXmlKey(String key) {
    if (key.isEmpty()) {
        return false;
    }
    char firstChar = key.charAt(0);
    if (!isValidXmlKeyStart(firstChar)) {
        return false;
    }
    for (int i = 1; i < key.length(); i++) {
        char c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.')) {
            return false;
        }
    }
    return true;
}

/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 */
public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) {
        return "_";
    }
    if (syntax == Syntax.xml && !isValidXmlKey(key)) {
        key = xmlKeyReplace.matcher(key).replaceAll("_");
        if (!isValidXmlKeyStart(key.charAt(0))) {
            key = StringUtil.concat('_', key);
        }
    } else if (syntax == Syntax.html && !isValidHtmlKey(key)) {
        key = htmlKeyReplace.matcher(key).replaceAll("_");
    }
    return key;
}

/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 */
public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) {
        return "_";
    }
    if (syntax == Syntax.xml) {
        if (!isValidXmlKey(key)) {
            key = xmlKeyReplace.matcher(key).replaceAll("_");
            if (!isValidXmlKeyStart(key.charAt(0))) {
                key = StringUtil.concat('_', key);
            }
        }
    } else if (syntax == Syntax.html) {
        if (!isValidHtmlKey(key)) {
            key = htmlKeyReplace.matcher(key).replaceAll("_");
        }
    }
    return key;
}

/**
 * Checks that the key is a valid XML key
 */
private static boolean isValidXmlKey(String key) {
    if (key.isEmpty()) {
        return false;
    }
    char firstChar = key.charAt(0);
    if (!isValidXmlKeyStart(firstChar)) {
        return false;
    }
    for (int i = 1; i < key.length(); i++) {
        char c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.')) {
            return false;
        }
    }
    return true;
}

/**
 * Checks that the key is a valid HTML key
 */
private static boolean isValidHtmlKey(String key) {
    if (key.isEmpty()) {
        return false;
    }
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=') {
            return false;
        }
    }
    return true;
}

/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 */
public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) {
        return "_";
    }
    if (syntax == Syntax.xml) {
        if (!isValidXmlKey(key)) {
            key = xmlKeyReplace.matcher(key).replaceAll("_");
            if (!isValidXmlKeyStart(key.charAt(0))) {
                key = StringUtil.concat('_', key);
            }
        }
    } else if (syntax == Syntax.html) {
        if (!isValidHtmlKey(key)) {
            key = htmlKeyReplace.matcher(key).replaceAll("_");
        }
    }
    return key;
}

/**
 * Checks that the character can start an XML name
 */
private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

/**
 * Checks that the key is a valid XML key
 */
private static boolean isValidXmlKey(String key) {
    if (key.isEmpty()) {
        return false;
    }
    char firstChar = key.charAt(0);
    if (!isValidXmlKeyStart(firstChar)) {
        return false;
    }
    for (int i = 1; i < key.length(); i++) {
        char c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.')) {
            return false;
        }
    }
    return true;
}

/**
 * Checks that the key is a valid HTML key
 */
private static boolean isValidHtmlKey(String key) {
    if (key.isEmpty()) {
        return false;
    }
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=') {
            return false;
        }
    }
    return true;
}

/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 */
public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) {
        return "_";
    }
    if (syntax == Syntax.xml) {
        if (isValidXmlKey(key)) {
            return key;
        } else {
            key = xmlKeyReplace.matcher(key).replaceAll("_");
            if (isValidXmlKeyStart(key.charAt(0))) {
                return key;
            } else {
                return StringUtil.concat('_', key);
            }
        }
    } else if (syntax == Syntax.html) {
        if (isValidHtmlKey(key)) {
            return key;
        } else {
            return htmlKeyReplace.matcher(key).replaceAll("_");
        }
    }
}