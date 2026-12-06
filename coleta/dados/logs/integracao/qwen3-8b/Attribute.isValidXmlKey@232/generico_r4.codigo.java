private static boolean isValidXmlKey(String key) {
    if (key == null || key.isEmpty()) {
        return false;
    }
    char firstChar = key.charAt(0);
    if (!isValidXmlKeyStart(firstChar)) {
        return false;
    }
    for (int i = 1; i < key.length(); i++) {
        char c = key.charAt(i);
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