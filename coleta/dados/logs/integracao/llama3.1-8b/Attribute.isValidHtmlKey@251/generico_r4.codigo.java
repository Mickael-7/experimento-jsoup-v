private static final Pattern HTML_KEY_PATTERN = Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f \"'/=]+");

/**
 * Check if the given key is a valid HTML key.
 * 
 * @param key the key to check
 * @return true if the key is valid, false otherwise
 */
private static boolean isValidHtmlKey(String key) {
    return HTML_KEY_PATTERN.matcher(key).matches();
}