private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        value = parseExtendedAttributeValue(cq);
    } else {
        value = parseQuotedAttributeValue(cq, quoted);
        if (!quoted) {
            boolean separated = cq.consumeWhitespace();
            if (!cq.isEmpty()) {
                Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
                String name = cq.consumeCssIdentifier();
                flag = attributeCase(name);
                Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
                cq.consumeWhitespace();
            }
        }
    }
    Validate.isTrue(cq.isEmpty(), "Unexpected token after attribute value");
    return new AttributeValue(value, flag);
}

private String parseExtendedAttributeValue(TokenQueue cq) {
    StringBuilder out = new StringBuilder();
    String whitespace = "";
    while (!cq.isEmpty()) {
        String part = cq.consumeCssValue(true);
        StringBuilder nextWhitespace = new StringBuilder();
        while (cq.matchesWhitespace()) nextWhitespace.append(cq.consume());
        CaseSensitivity nextFlag = attributeCase(part);
        if (cq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default) {
            flag = nextFlag;
        } else {
            out.append(whitespace).append(part);
            whitespace = nextWhitespace.toString();
        }
    }
    return out.toString();
}

private String parseQuotedAttributeValue(TokenQueue cq, boolean quoted) {
    Validate.isTrue(!cq.isEmpty(), "Attribute value expected");
    char quote = quoted ? cq.consume() : '"';
    StringBuilder value = new StringBuilder();
    while (!cq.isEmpty()) {
        char c = cq.consume();
        if (c == '\\' && !cq.isEmpty()) {
            c = cq.consume();
        }
        if (c == quote) {
            break;
        }
        value.append(c);
    }
    return value.toString();
}