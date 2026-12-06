private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKeyStart(key.charAt(0)) && isValidHtmlKeyContent(key);
}

private static boolean isValidHtmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || (c == '_');
}

private static boolean isValidHtmlKeyContent(String key) {
    final int length = key.length();
    if (length == 0) return false;
    for (int i = 1; i < length; i++) {
        char c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_'))
            return false;
    }
    return true;
}

private static boolean isBooleanAttribute(String key) {
    return Arrays.binarySearch(booleanAttributes, Normalizer.asciiLowerCase(key)) >= 0;
}

private static String getValidHtmlKey(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    key = StringUtil.trimAsciiWhitespace(key);
    if (syntax == Syntax.html && !isValidHtmlKey(key)) {
        key = htmlKeyReplace.matcher(key).replaceAll("_");
    }
    return key;
}