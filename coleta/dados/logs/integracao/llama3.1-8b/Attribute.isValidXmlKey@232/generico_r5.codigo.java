public String getValidXmlKey(String key) {
    return getValidKey(key, Syntax.xml);
}

private static boolean isValidXmlKey(String key) {
    return xmlKeyRegex.matcher(key).matches();
}

private static final Pattern xmlKeyRegex = Pattern.compile("^[a-zA-Z_:][\\w:.]*$");

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    return syntax == Syntax.xml ? xmlKeyRegex.matcher(key).replaceAll("_") : htmlKeyRegex.matcher(key).replaceAll("_");
}

private static final Pattern htmlKeyRegex = Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f \"'/=]+");