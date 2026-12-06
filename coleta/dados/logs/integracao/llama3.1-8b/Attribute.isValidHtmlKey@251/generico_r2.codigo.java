private static boolean isValidHtmlKey(String key) {
    return isAsciiWhitespace(key) && isValidHtmlChar(key);
}

private static boolean isAsciiWhitespace(String key) {
    return key.trim().isEmpty();
}

private static boolean isValidHtmlChar(String key) {
    // =~ [\x00-\x1f\x7f-\x9f "'/=]+
    for (char c : key.toCharArray()) {
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
    }
    return true;
}

private static String getValidKey(String key, Syntax syntax) {
    if (syntax == Syntax.xml) {
        return getValidXmlKey(key);
    } else {
        return getValidHtmlKey(key);
    }
}

private static String getValidXmlKey(String key) {
    // =~ [a-zA-Z_:][-a-zA-Z0-9_:.]*
    if (!isValidXmlKeyStart(key.charAt(0))) {
        key = StringUtil.concat('_', key);
    }
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.')) {
            key = key.substring(0, i) + '_' + key.substring(i + 1);
        }
    }
    return key;
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

private static String getValidHtmlKey(String key) {
    // =~ [\x00-\x1f\x7f-\x9f "'/=]+
    StringBuilder sb = StringUtil.borrowBuilder();
    for (char c : key.toCharArray()) {
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=') {
            StringUtil.append(sb, '_');
        } else {
            StringUtil.append(sb, c);
        }
    }
    return StringUtil.releaseBuilder(sb);
}