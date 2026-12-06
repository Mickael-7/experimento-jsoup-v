private AttributeValue consumeAttributeValue(TokenQueue tq, boolean extendedValues) {
    Evaluator evaluator = null;
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;

    if (extendedValues) {
        value = parseExtendedAttributeValue(tq, flag);
    } else {
        value = parseSimpleAttributeValue(tq, flag);
    }

    return new AttributeValue(value, flag);
}

private String parseExtendedAttributeValue(TokenQueue tq, CaseSensitivity flag) {
    StringBuilder out = new StringBuilder();
    String whitespace = "";
    while (!tq.isEmpty()) {
        String part = tq.consumeCssValue(true);
        StringBuilder nextWhitespace = new StringBuilder();
        while (tq.matchesWhitespace()) nextWhitespace.append(tq.consume());
        CaseSensitivity nextFlag = attributeCase(part);
        if (tq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default)
            flag = nextFlag;
        else
            out.append(whitespace).append(part);
        whitespace = nextWhitespace.toString();
    }
    return out.toString();
}

private String parseSimpleAttributeValue(TokenQueue tq, CaseSensitivity flag) {
    Validate.isFalse(tq.isEmpty(), "Attribute value expected");
    String value = tq.consumeCssValue();
    boolean separated = tq.consumeWhitespace();
    if (!tq.isEmpty()) {
        Validate.isTrue(separated, "Attribute flag must follow a quoted value or whitespace");
        String name = tq.consumeCssIdentifier();
        flag = attributeCase(name);
        Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
        tq.consumeWhitespace();
    }
    Validate.isTrue(tq.isEmpty(), "Unexpected token after attribute value");
    return value;
}

private static final class AttributeValue {
    final String value;
    final CaseSensitivity flag;

    AttributeValue(String value, CaseSensitivity flag) {
        this.value = value;
        this.flag = flag;
    }
}