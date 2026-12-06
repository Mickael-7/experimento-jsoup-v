boolean useCurrentOrForeignInsert(Token token) {
    if (stack.isEmpty()) {
        return true;
    }

    Element adjustedCurrent = adjustedCurrentElement();
    String namespace = adjustedCurrent.tag().namespace();

    if (NamespaceHtml.equals(namespace)) {
        return true;
    }

    if (isMathmlTextIntegration(adjustedCurrent)) {
        if (token.isStartTag()) {
            String tagName = token.asStartTag().normalName();
            return !("mglyph".equals(tagName) || "malignmark".equals(tagName));
        }
        if (token.isCharacter()) {
            return true;
        }
    }

    if (isHtmlIntegration(adjustedCurrent) && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    return token.isEOF();
}