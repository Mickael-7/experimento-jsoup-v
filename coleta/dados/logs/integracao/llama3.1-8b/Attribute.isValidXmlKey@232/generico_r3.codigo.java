private static boolean isValidXmlKey(String key) {
    return isValidXmlKey(key, null);
}

private static boolean isValidXmlKey(String key, @Nullable Document.OutputSettings out) {
    return isValidXmlKey(key, out == null ? Syntax.xml : out.syntax());
}

private static boolean isValidXmlKey(String key, Syntax syntax) {
    if (syntax == Syntax.xml) {
        return isValidXmlKey(key, 0);
    } else {
        return true; // HTML keys are allowed in XML as well
    }
}

private static boolean isValidXmlKey(String key, int start) {
    // =~ [a-zA-Z_:][-a-zA-Z0-9_:.]*
    final int length = key.length();
    if (length == 0) return false;
    char c = key.charAt(start);
    if (!isValidXmlKeyStart(c)) return false;
    for (int i = start + 1; i < length; i++) {
        c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.'))
            return false;
    }
    return true;
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}