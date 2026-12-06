private boolean useCurrentOrForeignInsert(Token token) {
    // https://html.spec.whatwg.org/multipage/parsing.html#tree-construction
    // If the stack of open elements is empty
    if (stack.isEmpty()) {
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
        if (token.isStartTag() && !"mglyph".equals(token.asStartTag().normalName) && !"malignmark".equals(token.asStartTag().normalName)) {
            return true;
        }
        if (token.isCharacter()) {
            return true;
        }
    }

    // If the adjusted current node is a MathML annotation-xml element and the token is a start tag whose tag name is "svg"
    if (Parser.NamespaceMathml.equals(ns) && el.nameIs("annotation-xml") && token.isStartTag() && "svg".equals(token.asStartTag().normalName)) {
        return true;
    }

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el) && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    // If the token is an end-of-file token
    return token.isEOF();
}

private boolean isMathmlTextIntegration(Element el) {
    // A node is a MathML text integration point if it is one of the following elements:
    // A MathML mi element
    // A MathML mo element
    // A MathML mn element
    // A MathML ms element
    // A MathML mtext element
    return (Parser.NamespaceMathml.equals(el.tag().namespace()) && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
}

private boolean isHtmlIntegration(Element el) {
    // A node is an HTML integration point if it is one of the following elements:
    // A MathML annotation-xml element whose start tag token had an attribute with the name "encoding" whose value was an ASCII case-insensitive match for the string "text/html"
    // A MathML annotation-xml element whose start tag token had an attribute with the name "encoding" whose value was an ASCII case-insensitive match for the string "application/xhtml+xml"
    // An SVG foreignObject element
    // An SVG desc element
    // An SVG title element
    if (Parser.NamespaceMathml.equals(el.tag().namespace()) && el.nameIs("annotation-xml")) {
        String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
        if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml")) {
            return true;
        }
    }
    // note using .tagName for case-sensitive hit here of foreignObject
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}