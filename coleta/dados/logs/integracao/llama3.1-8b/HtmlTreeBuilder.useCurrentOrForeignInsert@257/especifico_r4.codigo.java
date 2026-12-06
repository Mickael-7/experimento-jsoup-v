private boolean useCurrentOrForeignInsert(Token token) {
    if (noscriptState != null && state != HtmlTreeBuilderState.Text)
        return true;

    if (isFragmentParsing() || stack.isEmpty())
        return true;

    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    if (NamespaceHtml.equals(ns))
        return true;

    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag() && !"mglyph".equals(token.asStartTag().normalName) && !"malignmark".equals(token.asStartTag().normalName))
            return true;
        if (token.isCharacter())
            return true;
    }

    if (Parser.NamespaceMathml.equals(ns) && el.nameIs("annotation-xml") && token.isStartTag() && "svg".equals(token.asStartTag().normalName))
        return true;

    if (isHtmlIntegration(el) && (token.isStartTag() || token.isCharacter()))
        return true;

    return token.isEOF();
}

private boolean isMathmlTextIntegration(Element el) {
    return Parser.NamespaceMathml.equals(el.tag().namespace()) && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration);
}

private boolean isHtmlIntegration(Element el) {
    return (Parser.NamespaceMathml.equals(el.tag().namespace()) && el.nameIs("annotation-xml") && (StringUtil.inSorted(el.attr("encoding"), new String[]{"text/html", "application/xhtml+xml"})))
        || Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}

private boolean isMathmlTextIntegration2(Element el) {
    return Parser.NamespaceMathml.equals(el.tag().namespace()) && StringUtil.inSorted(el.normalName(), new String[]{"mi", "mo", "mn", "ms", "mtext"});
}

private boolean isHtmlEl(Element el) {
    return NamespaceHtml.equals(el.tag().namespace());
}

private boolean isHtmlIntegration2(Element el) {
    return Parser.NamespaceMathml.equals(el.tag().namespace()) && el.nameIs("annotation-xml") && StringUtil.inSorted(el.attr("encoding"), new String[]{"text/html", "application/xhtml+xml"})
        || Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), new String[]{"desc", "foreignObject", "title"});
}

private boolean isHtmlEl2(Element el) {
    return NamespaceHtml.equals(el.tag().namespace()) || Parser.NamespaceSvg.equals(el.tag().namespace()) || Parser.NamespaceMathml.equals(el.tag().namespace());
}

private HtmlTreeBuilderState dispatch = useCurrentOrForeignInsert(token) ? this.state : ForeignContent;