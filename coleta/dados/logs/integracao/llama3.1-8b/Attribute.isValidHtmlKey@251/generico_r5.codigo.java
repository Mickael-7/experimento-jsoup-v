private static boolean isValidHtmlKey(String key) {
    return key.matches("[^-a-zA-Z0-9/=]+");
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