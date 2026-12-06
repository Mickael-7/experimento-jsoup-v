private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKeyInternal(key);
}

private static boolean isValidHtmlKeyInternal(String key) {
    if (key.isEmpty()) {
        return false;
    }

    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if (isInvalidHtmlChar(c)) {
            return false;
        }
    }

    return true;
}

private static boolean isInvalidHtmlChar(char c) {
    return (c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=';
}