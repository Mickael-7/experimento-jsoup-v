boolean useCurrentOrForeignInsert(Token token) {
    if (stack.isEmpty()) {
        return true;
    }

    Element currentElement = adjustedCurrentElement();
    String namespace = currentElement.tag().namespace();

    if (NamespaceHtml.equals(namespace)) {
        return true;
    }

    if (isMathmlTextIntegration(currentElement)) {
        if (token.isStartTag()) {
            String tagName = token.asStartTag().normalName();
            if (!tagName.equals("mglyph") && !tagName.equals("malignmark")) {
                return true;
            }
        } else if (token.isCharacter()) {
            return true;
        }
    }

    if (isHtmlIntegration(currentElement) && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    return token.isEOF();
}

static boolean isMathmlTextIntegration(Element el) {
    return Parser.NamespaceMathml.equals(el.tag().namespace())
        && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration);
}

static boolean isHtmlIntegration(Element el) {
    if (Parser.NamespaceMathml.equals(el.tag().namespace())
        && el.nameIs("annotation-xml")) {
        String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
        return encoding.equals("text/html") || encoding.equals("application/xhtml+xml");
    }
    return Parser.NamespaceSvg.equals(el.tag().namespace())
        && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}