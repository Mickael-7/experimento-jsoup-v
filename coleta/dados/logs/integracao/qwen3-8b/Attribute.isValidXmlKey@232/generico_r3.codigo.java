private static boolean isValidXmlKey(String key) {
    return isValidXmlKeyInternal(key, isValidXmlKeyStart);
}

private static boolean isValidXmlKeyInternal(String key, boolean isValidStart) {
    if (key == null || key.isEmpty()) {
        return false;
    }
    final int length = key.length();
    char c = key.charAt(0);
    if (!isValidStart(c)) {
        return false;
    }
    for (int i = 1; i < length; i++) {
        c = key.charAt(i);
        if (!isValidXmlChar(c)) {
            return false;
        }
    }
    return true;
}

private static boolean isValidXmlChar(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.';
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}