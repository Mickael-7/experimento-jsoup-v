private static String trimAsciiWhitespace(String key) {
    return StringUtil.trimAsciiWhitespace(key);
}

private static String replaceInvalidXmlKeyStart(String key) {
    if (!isValidXmlKeyStart(key.charAt(0))) {
        return StringUtil.concat('_', key);
    }
    return key;
}

private static String replaceInvalidXmlKey(String key) {
    return xmlKeyReplace.matcher(key).replaceAll("_");
}

private static String replaceInvalidHtmlKey(String key) {
    return htmlKeyReplace.matcher(key).replaceAll("_");
}

private static boolean isValidXmlKeyStart(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == ':';
}

private static boolean isValidXmlKey(String key) {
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

private static String getValidKey(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml) {
        key = replaceInvalidXmlKey(replaceInvalidXmlKeyStart(key));
    } else if (syntax == Syntax.html) {
        key = replaceInvalidHtmlKey(key);
    }
    return key;
}

private static void htmlNoCollapse(String key, @Nullable String val, QuietAppendable accum, Document.OutputSettings out) {
    // structured like this so that Attributes can check we can write first, so it can add whitespace correctly
    accum.append(key);
    if (val != null) {
        accum.append("=\"");
        Entities.escape(accum, val, out, Entities.ForAttribute); // preserves whitespace
        accum.append('"');
    }
}

private static void htmlCollapse(String key, @Nullable String val, QuietAppendable accum, Document.OutputSettings out) {
    if (shouldCollapseAttribute(key, val, out)) {
        htmlNoCollapse(key, null, accum, out);
    } else {
        htmlNoCollapse(key, val, accum, out);
    }
}

private static void html(String key, @Nullable String val, QuietAppendable accum, Document.OutputSettings out) {
    htmlCollapse(key, val, accum, out);
}

public static String getValidKey(String key, Syntax syntax) {
    return getValidKeyImpl(key, syntax);
}

private static String getValidKeyImpl(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml) {
        key = replaceInvalidXmlKey(replaceInvalidXmlKeyStart(key));
    } else if (syntax == Syntax.html) {
        key = replaceInvalidHtmlKey(key);
    }
    return key;
}

public static String html(String key, @Nullable String val, QuietAppendable accum, Document.OutputSettings out) {
    html(key, val, accum, out);
    return accum.toString();
}

public static boolean isValidXmlKey(String key) {
    return isValidXmlKeyImpl(key);
}

private static boolean isValidXmlKeyImpl(String key) {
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

public static boolean isValidHtmlKey(String key) {
    return isValidHtmlKeyImpl(key);
}

private static boolean isValidHtmlKeyImpl(String key) {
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

public static boolean shouldCollapseAttribute(final String key, @Nullable final String val, final Document.OutputSettings out) {
    return (out.syntax() == Syntax.html &&
            (val == null || (val.isEmpty() || Normalizer.equalsIgnoreAsciiCase(val, key)) && Attribute.isBooleanAttribute(key)));
}

public static String getValidKey(String key, Syntax syntax) {
    return getValidKeyImpl(key, syntax);
}

private static String getValidKeyImpl(String key, Syntax syntax) {
    if (key.isEmpty()) return "_";
    if (syntax == Syntax.xml) {
        key = replaceInvalidXmlKey(replaceInvalidXmlKeyStart(key));
    } else if (syntax == Syntax.html) {
        key = replaceInvalidHtmlKey(key);
    }
    return key;
}

public static String html(String key, @Nullable String val, QuietAppendable accum, Document.OutputSettings out) {
    html(key, val, accum, out);
    return accum.toString();
}

public static boolean isValidXmlKey(String key) {
    return isValidXmlKeyImpl(key);
}

private static boolean isValidXmlKeyImpl(String key) {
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

public static boolean isValidHtmlKey(String key) {
    return isValidHtmlKeyImpl(key);
}

private static boolean isValidHtmlKeyImpl(String key) {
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

public static boolean shouldCollapseAttribute(final String key, @Nullable final String val, final Document.OutputSettings out) {
    return (out.syntax() == Syntax.html &&
            (val == null || (val.isEmpty() || Normalizer.equalsIgnoreAsciiCase(val, key)) && Attribute.isBooleanAttribute(key)));
}