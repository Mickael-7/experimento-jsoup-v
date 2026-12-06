private static final String[] IMPLIED_END_TAGS = {
        "dd", "dt", "li", "optgroup", "option", "p", "rb", "rp", "rt", "rtc"};
private static final String[] THOROUGH_IMPLIED_END_TAGS = {
        "caption", "colgroup", "dd", "dt", "li", "optgroup", "option", "p", "rb", "rp", "rt", "rtc", "tbody", "td",
        "tfoot", "th", "thead", "tr"};
private static final String[] SCOPE_TAGS = {
        "applet", "caption", "html", "marquee", "object", "select", "table", "td", "template", "th"};
private static final String[] LIST_SCOPE_TAGS = {
        "ol", "ul"};
private static final String[] BUTTON_SCOPE_TAGS = {
        "button"};
private static final String[] TABLE_SCOPE_TAGS = {
        "html", "table", "template"};
private static final String[] SPECIAL_TAGS = {
        "address", "applet", "area", "article", "aside", "base", "basefont", "bgsound", "blockquote", "body", "br",
        "button", "center", "col", "colgroup", "dir", "div", "dl", "embed", "fieldset", "figcaption", "figure",
        "footer", "form", "frame", "frameset", "h1", "h2", "h3", "h4", "h5", "h6", "head", "header", "hgroup", "hr",
        "html", "iframe", "img", "input", "keygen", "listing", "main", "marquee", "menu", "meta", "nav", "noembed",
        "noframes", "noscript", "object", "plaintext", "pre", "script", "search", "section", "select", "source", "style",
        "summary", "table", "tbody", "td", "template", "textarea", "tfoot", "th", "thead", "title", "track", "ul", "wbr", "xmp"};

private static boolean isImpliedEnd(String tag) {
    return StringUtil.inSorted(tag, IMPLIED_END_TAGS);
}

private static boolean isThoroughImpliedEnd(String tag) {
    return StringUtil.inSorted(tag, THOROUGH_IMPLIED_END_TAGS);
}

private static boolean isScope(String tag) {
    return StringUtil.inSorted(tag, SCOPE_TAGS);
}

private static boolean isListScope(String tag) {
    return StringUtil.inSorted(tag, LIST_SCOPE_TAGS);
}

private static boolean isButtonScope(String tag) {
    return StringUtil.inSorted(tag, BUTTON_SCOPE_TAGS);
}

private static boolean isTableScope(String tag) {
    return StringUtil.inSorted(tag, TABLE_SCOPE_TAGS);
}

private static boolean isSpecial(String tag) {
    return StringUtil.inSorted(tag, SPECIAL_TAGS);
}

static int optionsFor(String normalName, String namespace) {
    int options = 0;

    switch (namespace) {
        case NamespaceHtml:
            if (isImpliedEnd(normalName))         options |= ImpliedEnd;
            if (isThoroughImpliedEnd(normalName)) options |= ThoroughImpliedEnd;
            if (isScope(normalName))              options |= Scope;
            if (isListScope(normalName))          options |= ListScope;
            if (isButtonScope(normalName))        options |= ButtonScope;
            if (isTableScope(normalName))         options |= TableScope;
            if (isSpecial(normalName))            options |= Special;
            break;
        case NamespaceMathml:
            if (isScope(normalName))              options |= Scope | Special;
            break;
        case NamespaceSvg:
            if (isScope(normalName))              options |= Scope | Special;
            break;
    }

    return options;
}