/**
 * Checks if the key is a valid HTML key.
 *
 * @param key the key to check
 * @return true if the key is valid, false otherwise
 */
public static boolean isValidHtmlKey(String key) {
    return isValidHtmlKey(key, null);
}

/**
 * Checks if the key is a valid HTML key for the given output settings.
 *
 * @param key the key to check
 * @param out the output settings
 * @return true if the key is valid, false otherwise
 */
public static boolean isValidHtmlKey(String key, @Nullable Document.OutputSettings out) {
    return !htmlKeyReplace.matcher(key).find();
}

private static final Pattern htmlKeyReplace = Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f \"'/=]+");