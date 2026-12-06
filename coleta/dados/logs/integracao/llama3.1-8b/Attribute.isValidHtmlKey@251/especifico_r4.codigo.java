private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKeyStart(key.charAt(0)) && isValidHtmlKeyBody(key);
}

private static boolean isValidHtmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

private static boolean isValidHtmlKeyBody(String key) {
    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
    }
    return true;
}