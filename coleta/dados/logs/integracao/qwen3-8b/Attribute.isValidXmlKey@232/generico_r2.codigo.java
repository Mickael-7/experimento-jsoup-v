private static boolean isValidXmlKey(String key) {
    return isValidXmlKeyInternal(key, isValidXmlKeyStart);
}

private static boolean isValidXmlKeyInternal(String key, java.util.function.Predicate<Character> isValidChar) {
    if (key == null || key.isEmpty()) {
        return false;
    }

    for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if (i == 0 && !isValidChar.test(c)) {
            return false;
        }
        if (i > 0 && !isValidChar.test(c)) {
            return false;
        }
    }
    return true;
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}