private static final Pattern xmlKeyReplace = Pattern.compile("[^-a-zA-Z0-9_:.]+");

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

private boolean isValidXmlKeyInner(String key) {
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

private static boolean isValidXmlKey(String key) {
    return isValidXmlKeyInner(key) && isValidXmlKeyReplace(key);
}

private static boolean isValidXmlKeyReplace(String key) {
    return !xmlKeyReplace.matcher(key).find();
}