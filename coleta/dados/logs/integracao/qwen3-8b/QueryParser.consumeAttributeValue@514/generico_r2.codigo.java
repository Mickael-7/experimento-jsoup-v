private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        value = consumeExtendedAttributeValue(cq);
    } else {
        value = consumeQuotedAttributeValue(cq, quoted);
        if (!quoted && !cq.isEmpty()) {
            flag = parseCaseFlag(cq);
        }
    }
    return new AttributeValue(value, flag);
}

private String consumeExtendedAttributeValue(TokenQueue cq) {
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

private String consumeQuotedAttributeValue(TokenQueue cq, boolean quoted) {
    Validate.isTrue(!cq.isEmpty(), "Attribute value expected");
    char quote = quoted ? cq.consume() : '"';
    String value = cq.consumeUntil(quote);
    Validate.isTrue(!value.isEmpty(), "Attribute value cannot be empty");
    Validate.isTrue(cq.consume() == quote, "Unbalanced quote in attribute value");
    return value;
}

private CaseSensitivity parseCaseFlag(TokenQueue cq) {
    cq.consumeWhitespace();
    String name = cq.consumeCssIdentifier();
    return attributeCase(name);
}