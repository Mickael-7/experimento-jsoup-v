private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    String key = consumeAttributeName(cq, cq.matchChomp(':') ? "*" : cq.consumeCssIdentifier());
    cq.consumeWhitespace();
    Validate.isTrue(cq.isEmpty() || cq.matchesAny(SequenceEnders), "Attribute value expected");
    return extendedValues
        ? consumeAttributeValueExtended(cq)
        : consumeAttributeValueSimple(cq);
}

private AttributeValue consumeAttributeValueSimple(TokenQueue cq) {
    Validate.isTrue(cq.matchesAny(SequenceEnders), "Attribute value expected");
    String value = cq.consumeCssValue();
    Validate.isTrue(cq.isEmpty(), "Attribute flag must follow a value");
    return new AttributeValue(value, CaseSensitivity.Default);
}

private AttributeValue consumeAttributeValueExtended(TokenQueue cq) {
    Validate.isTrue(cq.matchesAny(SequenceEnders), "Attribute value expected");
    StringBuilder out = new StringBuilder();
    String whitespace = "";
    while (!cq.isEmpty()) {
        String part = cq.consumeCssValue(true);
        StringBuilder nextWhitespace = new StringBuilder();
        while (cq.matchesWhitespace()) nextWhitespace.append(cq.consume());
        CaseSensitivity nextFlag = attributeCase(part);
        if (cq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default)
            return new AttributeValue(out.toString(), nextFlag);
        else
            out.append(whitespace).append(part);
        whitespace = nextWhitespace.toString();
    }
    return new AttributeValue(out.toString(), CaseSensitivity.Default);
}