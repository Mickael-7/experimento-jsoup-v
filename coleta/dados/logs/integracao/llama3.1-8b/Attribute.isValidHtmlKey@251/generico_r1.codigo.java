private static boolean isValidHtmlKey(String key) {
    return isValidHtmlKey(key, null);
}

private static boolean isValidHtmlKey(String key, @Nullable Document.OutputSettings out) {
    return isValidHtmlKeyPattern(key, out == null ? Syntax.html : out.syntax());
}

private static boolean isValidHtmlKeyPattern(String key, Syntax syntax) {
    // =~ [\x00-\x1f\x7f-\x9f "'/=]+
    final int length = key.length();
    if (length == 0) return false;
    for (int i = 0; i < length; i++) {
        char c = key.charAt(i);
        if ((c <= 0x1f) || (c >= 0x7f && c <= 0x9f) || c == ' ' || c == '"' || c == '\'' || c == '/' || c == '=')
            return false;
    }
    return true;
}

private static final Pattern htmlKeyReplace = Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f \"'/=]+");

/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.

 @param key    the input key
 @param syntax HTML or XML
 @return a valid key for the output syntax
 */
public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml && !isValidXmlKey(key)) {
        key = xmlKeyReplace.matcher(key).replaceAll("_");
        if (!isValidXmlKeyStart(key.charAt(0)))
            key = StringUtil.concat('_', key);
    } else if (syntax == Syntax.html && !isValidHtmlKey(key)) {
        key = htmlKeyReplace.matcher(key).replaceAll("_");
    }
    return key;
}