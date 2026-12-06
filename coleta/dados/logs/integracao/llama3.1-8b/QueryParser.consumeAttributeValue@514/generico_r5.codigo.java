private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    return parseAttributeValue(cq, extendedValues);
}

private AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        return parseExtendedAttributeValue(cq, flag);
    } else {
        return parseQuotedAttributeValue(cq, flag);
    }
}

private AttributeValue parseExtendedAttributeValue(TokenQueue cq, CaseSensitivity flag) {
    StringBuilder out = new StringBuilder();
    String whitespace = "";
    while (!cq.isEmpty()) {
        String part = cq.consumeCssValue(true);
        StringBuilder nextWhitespace = new StringBuilder();
        while (cq.matchesWhitespace()) nextWhitespace.append(cq.consume());
        CaseSensitivity nextFlag = attributeCase(part);
        if (cq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default)
            flag = nextFlag;
        else
            out.append(whitespace).append(part);
        whitespace = nextWhitespace.toString();
    }
    return new AttributeValue(out.toString(), flag);
}

private AttributeValue parseQuotedAttributeValue(TokenQueue cq, CaseSensitivity flag) {
    String value = cq.consumeCssValue();
    boolean separated = cq.consumeWhitespace();
    if (!cq.isEmpty()) {
        Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
        String name = cq.consumeCssIdentifier();
        flag = attributeCase(name);
        Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
        cq.consumeWhitespace();
    }
    return new AttributeValue(value, flag);
}

private CaseSensitivity attributeCase(String value) {
    String name = asciiLowerCase(value);
    return name.equals("i") ? CaseSensitivity.Insensitive :
        name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
}