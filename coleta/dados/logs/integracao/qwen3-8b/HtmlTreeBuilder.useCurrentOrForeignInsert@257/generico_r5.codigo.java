boolean useCurrentOrForeignInsert(Token token) {
    if (stack.isEmpty()) {
        return true;
    }

    Element adjustedCurrentElement = adjustedCurrentElement();
    String namespace = adjustedCurrentElement.tag().namespace();

    if (NamespaceHtml.equals(namespace)) {
        return true;
    }

    if (isMathmlTextIntegration(adjustedCurrentElement)) {
        if (token.isStartTag()) {
            String tagName = token.asStartTag().normalName();
            return !("mglyph".equals(tagName) || "malignmark".equals(tagName));
        }
        if (token.isCharacter()) {
            return true;
        }
    }

    if (isHtmlIntegration(adjustedCurrentElement) && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    return token.isEOF();
}