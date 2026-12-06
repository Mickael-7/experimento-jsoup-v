private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        value = parseExtendedAttributeValue(cq);
    } else {
        value = parseSimpleAttributeValue(cq, quoted);
        if (!quoted) {
            flag = parseCaseFlag(cq);
        }
    }
    return new AttributeValue(value, flag);
}

private String parseExtendedAttributeValue(TokenQueue cq) {
    StringBuilder valueBuilder = new StringBuilder();
    String whitespace = "";
    while (!cq.isEmpty()) {
        String part = cq.consumeCssValue(true);
        StringBuilder nextWhitespace = new StringBuilder();
        while (cq.matchesWhitespace()) {
            nextWhitespace.append(cq.consume());
        }
        valueBuilder.append(whitespace).append(part);
        whitespace = nextWhitespace.toString();
    }
    return valueBuilder.toString();
}

private String parseSimpleAttributeValue(TokenQueue cq, boolean quoted) {
    Validate.isTrue(!cq.isEmpty(), "Attribute value expected");
    String value = quoted ? cq.consumeQuotedValue() : cq.consumeCssValue();
    return value;
}

private CaseSensitivity parseCaseFlag(TokenQueue cq) {
    if (cq.isEmpty()) {
        return CaseSensitivity.Default;
    }
    cq.consumeWhitespace();
    String name = cq.consumeCssIdentifier();
    return attributeCase(name);
}