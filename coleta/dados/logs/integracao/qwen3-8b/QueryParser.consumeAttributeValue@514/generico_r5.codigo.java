private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        value = parseExtendedAttributeValue(cq);
    } else {
        value = parseQuotedAttributeValue(cq, quoted);
        if (!quoted && !cq.isEmpty()) {
            flag = parseCaseFlag(cq);
        }
    }
    return new AttributeValue(value, flag);
}

private String parseExtendedAttributeValue(TokenQueue cq) {
    StringBuilder out = new StringBuilder();
    String whitespace = "";
    while (!cq.isEmpty()) {
        String part = cq.consumeCssValue(true);
        StringBuilder nextWhitespace = new StringBuilder();
        while (cq.matchesWhitespace()) nextWhitespace.append(cq.consume());
        if (cq.isEmpty() && out.length() != 0) {
            // Handle case flag if present
            if (nextWhitespace.length() > 0) {
                whitespace = nextWhitespace.toString();
            }
        } else {
            out.append(whitespace).append(part);
            whitespace = nextWhitespace.toString();
        }
    }
    return out.toString();
}

private String parseQuotedAttributeValue(TokenQueue cq, boolean quoted) {
    Validate.isTrue(!cq.isEmpty(), "Attribute value expected");
    char quote = quoted ? (cq.peek() == '\'' ? '\'' : '"') : 0;
    String value = cq.consumeCssValue();
    if (quoted) {
        Validate.isTrue(value.length() > 0 && value.charAt(0) == quote && value.charAt(value.length() - 1) == quote,
                "Attribute value must be quoted");
        value = value.substring(1, value.length() - 1);
    }
    return value;
}

private CaseSensitivity parseCaseFlag(TokenQueue cq) {
    Validate.isTrue(!cq.isEmpty(), "Attribute flag expected");
    String name = cq.consumeCssIdentifier();
    return attributeCase(name);
}