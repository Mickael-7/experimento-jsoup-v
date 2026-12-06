private boolean useCurrentOrForeignInsert(Token token) {
    if (isInEmptyStack()) return true;

    final Element adjustedCurrentElement = adjustedCurrentElement();
    final String ns = adjustedCurrentElement.tag().namespace();

    if (isHtmlElement(adjustedCurrentElement)) return true;

    if (isMathmlTextIntegration(adjustedCurrentElement)) {
        if (token.isStartTag() && !"mglyph".equals(token.asStartTag().normalName) && !"malignmark".equals(token.asStartTag().normalName)) return true;
        if (token.isCharacter()) return true;
    }

    if (isMathmlAnnotationXml(adjustedCurrentElement) && token.isStartTag() && "svg".equals(token.asStartTag().normalName)) return true;

    if (isHtmlIntegration(adjustedCurrentElement) && (token.isStartTag() || token.isCharacter())) return true;

    if (token.isEOF()) return true;

    return false;
}

private boolean isInEmptyStack() {
    return stack.isEmpty();
}

private boolean isHtmlElement(Element element) {
    return NamespaceHtml.equals(element.tag().namespace());
}

private boolean isMathmlTextIntegration(Element element) {
    return Parser.NamespaceMathml.equals(element.tag().namespace()) && StringUtil.inSorted(element.normalName(), TagMathMlTextIntegration);
}

private boolean isMathmlAnnotationXml(Element element) {
    return Parser.NamespaceMathml.equals(element.tag().namespace()) && element.nameIs("annotation-xml");
}

private boolean isHtmlIntegration(Element element) {
    return Parser.NamespaceMathml.equals(element.tag().namespace()) && element.nameIs("annotation-xml") ||
           Parser.NamespaceSvg.equals(element.tag().namespace()) && StringUtil.inSorted(element.tagName(), TagSvgHtmlIntegration);
}

private Element adjustedCurrentElement() {
    return fragmentParsing && stack.size() == 1 && contextElement != null ? contextElement : currentElement();
}

private boolean isHtmlIntegration(Element element) {
    return Parser.NamespaceMathml.equals(element.tag().namespace()) && element.nameIs("annotation-xml") ||
           Parser.NamespaceSvg.equals(element.tag().namespace()) && StringUtil.inSorted(element.tagName(), TagSvgHtmlIntegration);
}