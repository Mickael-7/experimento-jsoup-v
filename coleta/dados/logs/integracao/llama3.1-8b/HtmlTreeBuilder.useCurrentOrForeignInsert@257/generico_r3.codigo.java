private boolean useCurrentOrForeignInsert(Token token) {
    if (state.isEmpty()) {
        return true;
    }

    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns)) {
        return true;
    }

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag()
                && !"mglyph".equals(token.asStartTag().normalName)
                && !"malignmark".equals(token.asStartTag().normalName)) {
            return true;
        }
        if (token.isCharacter()) {
            return true;
        }
    }

    // If the adjusted current node is a MathML annotation-xml element and the token is a start tag whose tag name is "svg"
    if (Parser.NamespaceMathml.equals(ns)
            && el.nameIs("annotation-xml")
            && token.isStartTag()
            && "svg".equals(token.asStartTag().normalName)) {
        return true;
    }

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el)
            && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    // If the token is an end-of-file token
    return token.isEOF();
}

private boolean isMathmlTextIntegration(Element el) {
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
            && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
}

private boolean isHtmlIntegration(Element el) {
    if (Parser.NamespaceMathml.equals(el.tag().namespace())
            && el.nameIs("annotation-xml")) {
        String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
        if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml")) {
            return true;
        }
    }
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}

private boolean isHtmlEl(Element el) {
    return NamespaceHtml.equals(el.tag().namespace());
}

private boolean isHtmlEl(Element el, String normalName) {
    return isHtmlEl(el) && el.normalName().equals(normalName);
}

private boolean isHtmlEl(Element el, String[] normalNames) {
    return isHtmlEl(el) && inSorted(el.normalName(), normalNames);
}

private boolean isSameFormattingElement(Element a, Element b) {
    return a.normalName().equals(b.normalName()) &&
            // a.namespace().equals(b.namespace()) &&
            a.attributes().equals(b.attributes());
}

private Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}