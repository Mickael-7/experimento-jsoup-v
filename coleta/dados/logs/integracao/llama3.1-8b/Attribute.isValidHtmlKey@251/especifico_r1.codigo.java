private static final String[] booleanAttributes = {
        "allowfullscreen", "async", "autofocus", "checked", "compact", "declare", "default", "defer", "disabled",
        "formnovalidate", "hidden", "inert", "ismap", "itemscope", "multiple", "muted", "nohref", "noresize",
        "noshade", "novalidate", "nowrap", "open", "readonly", "required", "reversed", "seamless", "selected",
        "sortable", "truespeed", "typemustmatch"
};

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

private static boolean isValidHtmlKey(String key) {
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

/**
 * Get a valid key for the output syntax. Invalid character runs are replaced with {@code _}, and XML keys with
 * invalid starts are prefixed with {@code _}.
 *
 * @param key    the input key
 * @param syntax HTML or XML
 * @return a valid key for the output syntax
 */
public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml && !isValidXmlKey(key)) {
        key = xmlKey(key);
    } else if (syntax == Syntax.html && !isValidHtmlKey(key)) {
        key = htmlKey(key);
    }
    return key;
}

private static String xmlKey(String key) {
    return xmlKeyReplace(key);
}

private static String htmlKey(String key) {
    return htmlKeyReplace(key);
}

private static String xmlKeyReplace(String key) {
    return Pattern.compile("[^-a-zA-Z0-9_:.]+").matcher(key).replaceAll("_");
}

private static String htmlKeyReplace(String key) {
    return Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f \"'/=]+").matcher(key).replaceAll("_");
}

private static boolean isValidXmlKey(String key) {
    // =~ [a-zA-Z_:][-a-zA-Z0-9_:.]*
    final int length = key.length();
    if (length == 0) return false;
    char c = key.charAt(0);
    if (!isValidXmlKeyStart(c)) return false;
    for (int i = 1; i < length; i++) {
        c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.'))
            return false;
    }
    return true;
}

private static String getValidKeyForXml(String key) {
    if (key.isEmpty()) return "_";
    if (!isValidXmlKey(key)) {
        key = xmlKeyReplace(key);
        if (!isValidXmlKeyStart(key.charAt(0)))
            key = StringUtil.concat('_', key);
    }
    return key;
}

private static String getValidKeyForHtml(String key) {
    if (key.isEmpty()) return "_";
    if (!isValidHtmlKey(key)) {
        key = htmlKeyReplace(key);
    }
    return key;
}

/**
 * Get the HTML representation of this attribute; e.g. {@code href="index.html"}.
 *
 * @return HTML
 */
public String html() {
    StringBuilder sb = StringUtil.borrowBuilder();
    html(QuietAppendable.wrap(sb), new Document.OutputSettings());
    return StringUtil.releaseBuilder(sb);
}

void html(QuietAppendable accum, Document.OutputSettings out) {
    html(key, val, accum, out);
}

static void html(String key, @Nullable String val, QuietAppendable accum, Document.OutputSettings out) {
    key = getValidKey(key, out.syntax());
    htmlNoValidate(key, val, accum, out);
}

static void htmlNoValidate(String key, @Nullable String val, QuietAppendable accum, Document.OutputSettings out) {
    // structured like this so that Attributes can check we can write first, so it can add whitespace correctly
    accum.append(key);
    if (!shouldCollapseAttribute(key, val, out)) {
        accum.append("=\"");
        Entities.escape(accum, Attributes.checkNotNull(val), out, Entities.ForAttribute); // preserves whitespace
        accum.append('"');
    }
}

private static boolean shouldCollapseAttribute(final String key, @Nullable final String val, final Document.OutputSettings out) {
    return (out.syntax() == Syntax.html &&
            (val == null || (val.isEmpty() || Normalizer.equalsIgnoreAsciiCase(val, key)) && isBooleanAttribute(key)));
}

/**
 * Checks if this attribute name is defined as a boolean attribute in HTML5
 */
public static boolean isBooleanAttribute(final String key) {
    return Arrays.binarySearch(booleanAttributes, Normalizer.asciiLowerCase(key)) >= 0;
}