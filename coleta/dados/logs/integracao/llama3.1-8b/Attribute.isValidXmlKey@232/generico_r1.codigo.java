private static boolean isValidXmlKey(String key) {
    return isValidXmlKey(key, false);
}

private static boolean isValidXmlKey(String key, boolean allowPrefix) {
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
    return allowPrefix || !key.startsWith(":");
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}