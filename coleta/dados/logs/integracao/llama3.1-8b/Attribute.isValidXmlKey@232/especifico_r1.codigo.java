public boolean isValidXmlKey(String key) {
    return isValidXmlKeyStart(key.charAt(0)) && isValidXmlKeyBody(key);
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

private static boolean isValidXmlKeyBody(String key) {
    final int length = key.length();
    if (length == 0) return false;
    for (int i = 1; i < length; i++) {
        char c = key.charAt(i);
        if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == ':' || c == '.'))
            return false;
    }
    return true;
}

private static String replaceInvalidXmlChars(String key) {
    return xmlKeyReplace.matcher(key).replaceAll("_");
}

private static String prefixInvalidXmlKey(String key) {
    if (!isValidXmlKeyStart(key.charAt(0))) {
        return StringUtil.concat('_', key);
    }
    return key;
}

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

public static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml) {
        key = prefixInvalidXmlKey(replaceInvalidXmlChars(key));
    } else if (syntax == Syntax.html) {
        key = htmlKeyReplace.matcher(key).replaceAll("_");
    }
    return key;
}

private static boolean shouldCollapseAttribute(final String key, @Nullable final String val, final Document.OutputSettings out) {
    return (out.syntax() == Syntax.html &&
            (val == null || (val.isEmpty() || Normalizer.equalsIgnoreAsciiCase(val, key)) && isBooleanAttribute(key)));
}

private static boolean isBooleanAttribute(final String key) {
    return Arrays.binarySearch(booleanAttributes, Normalizer.asciiLowerCase(key)) >= 0;
}