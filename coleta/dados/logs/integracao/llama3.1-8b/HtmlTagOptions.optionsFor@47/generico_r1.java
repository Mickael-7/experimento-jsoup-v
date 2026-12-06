package org.jsoup.parser;

import org.jsoup.internal.StringUtil;

import static org.jsoup.parser.Parser.*;

/**
 Parser-only tag options used by the HTML tree builder.
 <p>These are cached on {@link Tag} so hot stack walks can check an option instead of searching
 the same sorted arrays repeatedly.</p>
 */
final class HtmlTagOptions {
    static final int Scope              = 1;
    static final int ListScope          = 1 << 1;
    static final int ButtonScope        = 1 << 2;
    static final int TableScope         = 1 << 3;
    static final int ImpliedEnd         = 1 << 4;
    static final int ThoroughImpliedEnd = 1 << 5;
    static final int Special            = 1 << 6;

    static final String[] ScopeTags = new String[]{ // a particular element in scope
            "applet", "caption", "html", "marquee", "object", "select", "table", "td", "template", "th"};
    static final String[] MathScopeTags = new String[]{"annotation-xml", "mi", "mn", "mo", "ms", "mtext"};
    static final String[] SvgScopeTags = new String[]{"desc", "foreignobject", "title"};
    static final String[] ListScopeTags = new String[]{"ol", "ul"};
    static final String[] ButtonScopeTags = new String[]{"button"};
    static final String[] TableScopeTags = new String[]{"html", "table", "template"};
    static final String[] ImpliedEndTags = new String[]{
            "dd", "dt", "li", "optgroup", "option", "p", "rb", "rp", "rt", "rtc"};
    static final String[] ThoroughImpliedEndTags = new String[]{
            "caption", "colgroup", "dd", "dt", "li", "optgroup", "option", "p", "rb", "rp", "rt", "rtc", "tbody", "td",
            "tfoot", "th", "thead", "tr"};
    static final String[] SpecialTags = new String[]{
            "address", "applet", "area", "article", "aside", "base", "basefont", "bgsound", "blockquote", "body", "br",
            "button", "caption", "center", "col", "colgroup", "dd", "details", "dir", "div", "dl", "dt", "embed",
            "fieldset", "figcaption", "figure", "footer", "form", "frame", "frameset", "h1", "h2", "h3", "h4", "h5",
            "h6", "head", "header", "hgroup", "hr", "html", "iframe", "img", "input", "keygen", "li", "link", "listing",
            "main", "marquee", "menu", "meta", "nav", "noembed", "noframes", "noscript", "object", "ol", "p", "param",
            "plaintext", "pre", "script", "search", "section", "select", "source", "style", "summary", "table", "tbody",
            "td", "template", "textarea", "tfoot", "th", "thead", "title", "tr", "track", "ul", "wbr", "xmp"};

    private HtmlTagOptions() {}

    /**
     Get parser options for a tag's normalized name and namespace.
     */
    static int optionsFor(String normalName, String namespace) {
    int options = 0;

    switch (namespace) {
        case NamespaceHtml:
            options |= getImpliedEndOption(normalName);
            options |= getThoroughImpliedEndOption(normalName);
            options |= getScopeOption(normalName);
            options |= getListScopeOption(normalName);
            options |= getButtonScopeOption(normalName);
            options |= getTableScopeOption(normalName);
            options |= getSpecialOption(normalName);
            break;
        case NamespaceMathml:
            options |= getMathScopeOption(normalName);
            break;
        case NamespaceSvg:
            options |= getSvgScopeOption(normalName);
            break;
    }

    return options;
}

    static int getImpliedEndOption(String normalName) {
    return StringUtil.inSorted(normalName, ImpliedEndHtmlTags) ? ImpliedEnd : 0;
}

    static int getThoroughImpliedEndOption(String normalName) {
    return StringUtil.inSorted(normalName, ThoroughImpliedEndHtmlTags) ? ThoroughImpliedEnd : 0;
}

    static int getScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, ScopeHtmlTags) ? Scope : 0;
}

    static int getListScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, ListScopeHtmlTags) ? ListScope : 0;
}

    static int getButtonScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, ButtonScopeHtmlTags) ? ButtonScope : 0;
}

    static int getTableScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, TableScopeHtmlTags) ? TableScope : 0;
}

    static int getSpecialOption(String normalName) {
    return StringUtil.inSorted(normalName, SpecialHtmlTags) ? Special : 0;
}

    static int getMathScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, MathScopeTags) ? (Scope | Special) : 0;
}

    static int getSvgScopeOption(String normalName) {
    return StringUtil.inSorted(normalName, SvgScopeTags) ? (Scope | Special) : 0;
}
}
