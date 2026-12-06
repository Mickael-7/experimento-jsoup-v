private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKey(key, null);
}

private static boolean isValidHtmlKey(String key, @Nullable Document.OutputSettings out) {
    return isValidHtmlKeyImpl(key, out == null ? null : out.syntax());
}

private static boolean isValidHtmlKeyImpl(String key, @Nullable Syntax syntax) {
    if (key.isEmpty()) return false;
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
        if (syntax == Syntax.xml && (c < 'a' || c > 'z' && c < 'A' && c > 'Z' && c != '_' && c != ':' && c != '.'))
            return false;
    }
    return true;
}

public static String getValidKey(String key, @Nullable Document.OutputSettings out) {
    if (key.isEmpty()) return "_";
    if (out == null) {
        if (!isValidHtmlKey(key)) key = htmlKeyReplace.matcher(key).replaceAll("_");
        return key;
    } else if (out.syntax() == Syntax.xml && !isValidXmlKey(key)) {
        key = xmlKeyReplace.matcher(key).replaceAll("_");
        if (!isValidXmlKeyStart(key.charAt(0)))
            key = StringUtil.concat('_', key);
    } else if (out.syntax() == Syntax.html && !isValidHtmlKey(key)) {
        key = htmlKeyReplace.matcher(key).replaceAll("_");
    }
    return key;
}

private static final Pattern htmlKeyReplace = Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f \"'/=]+");

private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKey(key, null);
}

private static boolean isValidHtmlKey(String key, @Nullable Document.OutputSettings out) {
    return isValidHtmlKey(key, out == null ? null : out.syntax());
}

private static boolean isValidHtmlKeyImpl(String key, @Nullable Syntax syntax) {
    if (key.isEmpty()) return false;
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
        if (syntax == Syntax.xml && (c < 'a' || c > 'z' && c < 'A' && c > 'Z' && c != '_' && c != ':' && c != '.'))
            return false;
    }
    return true;
}

public static String getValidKey(String key, Syntax syntax) {
    key = getValidKeyImpl(key, syntax);
    return key;
}

private static String getValidKeyImpl(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml && !isValidXmlKey(key)) {
        key = xmlKeyReplace.matcher(key).replaceAll("_");
        if (!isValidXmlKeyStart(key.charAt(0)))
            key = StringUtil.concat('_', key);
    } else if (syntax == Syntax.html && !isValidHtmlKey(key)) {
        key = htmlKeyReplace.matcher(key).replaceAll("_");
    }
    return key;
}

private static String getValidKeyImpl(String key) {
    return getValidKeyImpl(key, null);
}

private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKeyImpl(key);
}

private static boolean isValidHtmlKeyImpl(String key) {
    return isValidHtmlKeyImpl(key, null);
}

private static boolean isValidHtmlKeyImpl(String key, @Nullable Syntax syntax) {
    if (key.isEmpty()) return false;
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
        if (syntax == Syntax.xml && (c < 'a' || c > 'z' && c < 'A' && c > 'Z' && c != '_' && c != ':' && c != '.'))
            return false;
    }
    return true;
}