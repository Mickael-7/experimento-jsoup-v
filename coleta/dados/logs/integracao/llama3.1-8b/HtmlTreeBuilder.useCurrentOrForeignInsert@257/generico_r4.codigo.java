/**
 * Handles tokens in a noscript island as plain contained markup. This diverges from the spec intentionally so that
 * content is available in the DOM and round-trip serializable, but errant content won't change the parser's context
 * (e.g. an `a` won't kick out of InHead).
 *
 * @param token the token to process
 * @return true if the token should be processed using the current insertion mode, false otherwise
 */
private boolean useCurrentOrForeignInsert(Token token) {
    // https://html.spec.whatwg.org/multipage/parsing.html#tree-construction
    // If the stack of open elements is empty
    if (stack.isEmpty())
        return true;
    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns))
        return true;

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag()
                && !"mglyph".equals(token.asStartTag().normalName)
                && !"malignmark".equals(token.asStartTag().normalName))
                return true;
        if (token.isCharacter())
                return true;
    }
    // If the adjusted current node is a MathML annotation-xml element and the token is a start tag whose tag name is "svg"
    if (Parser.NamespaceMathml.equals(ns)
        && el.nameIs("annotation-xml")
        && token.isStartTag()
        && "svg".equals(token.asStartTag().normalName))
        return true;

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el)
        && (token.isStartTag() || token.isCharacter()))
        return true;

    // If the token is an end-of-file token
    return token.isEOF();
}

// Novo método para verificar se um elemento é um ponto de integração de texto MathML
private static boolean isMathmlTextIntegration(Element el) {
    /*
    A node é um ponto de integração de texto MathML se for um dos seguintes elementos:
    Um MathML mi elemento
    Um MathML mo elemento
    Um MathML mn elemento
    Um MathML ms elemento
    Um MathML mtext elemento
     */
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
        && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
}

// Novo método para verificar se um elemento é um ponto de integração de HTML
private static boolean isHtmlIntegration(Element el) {
    /*
    A node é um ponto de integração de HTML se for um dos seguintes elementos:
    Um MathML annotation-xml elemento cujo token de início tinha um atributo com o nome "encoding" cujo valor era uma ASCII case-insensitive match para a string "text/html"
    Um MathML annotation-xml elemento cujo token de início tinha um atributo com o nome "encoding" cujo valor era uma ASCII case-insensitive match para a string "application/xhtml+xml"
    Um elemento de objeto estrangeiro SVG
    Um elemento de descrição SVG
    Um elemento de título SVG
     */
    if (Parser.NamespaceMathml.equals(el.tag().namespace())
        && el.nameIs("annotation-xml")) {
        String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
        if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml"))
            return true;
    }
    // nota usando .tagName para atingir o nome do elemento estrangeiro para o caso sensível aqui de foreignObject
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}