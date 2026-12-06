private boolean useCurrentOrForeignInsert(Token token) {
    return useCurrentInsert(token) || useForeignInsert(token);
}

private boolean useCurrentInsert(Token token) {
    if (stack.isEmpty())
        return true;
    Element el = currentElement();
    if (isHtmlElement(el))
        return true;
    return false;
}

private boolean useForeignInsert(Token token) {
    if (stack.isEmpty())
        return true;
    Element el = currentElement();
    return isForeignElement(el);
}

private boolean isHtmlElement(Element el) {
    return NamespaceHtml.equals(el.tag().namespace());
}

private boolean isForeignElement(Element el) {
    return !isHtmlElement(el);
}

private boolean isMathmlTextIntegration(Element el) {
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
            && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
}

private boolean isHtmlIntegration(Element el) {
    if (Parser.NamespaceMathml.equals(el.tag().namespace())
            && el.nameIs("annotation-xml")) {
        String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
        if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml"))
            return true;
    }
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}