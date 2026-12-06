private boolean useCurrentOrForeignInsert(Token token) {
    if (stack.isEmpty()) {
        return true;
    }

    Element el = adjustedCurrentElement();
    String ns = el.tag().namespace();

    if (NamespaceHtml.equals(ns)) {
        return true;
    }

    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag() && !"mglyph".equals(token.asStartTag().normalName) && !"malignmark".equals(token.asStartTag().normalName)) {
            return true;
        }
        if (token.isCharacter()) {
            return true;
        }
    }

    if (Parser.NamespaceMathml.equals(ns) && el.nameIs("annotation-xml") && token.isStartTag() && "svg".equals(token.asStartTag().normalName)) {
        return true;
    }

    if (isHtmlIntegration(el) && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    return token.isEOF();
}

private boolean isHtmlIntegration(Element el) {
    if (Parser.NamespaceMathml.equals(el.tag().namespace()) && el.nameIs("annotation-xml")) {
        String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
        if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml")) {
            return true;
        }
    }
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}

private boolean isMathmlTextIntegration(Element el) {
    return Parser.NamespaceMathml.equals(el.tag().namespace()) && StringUtil.in(el.normalName(), TagMathMlTextIntegration);
}