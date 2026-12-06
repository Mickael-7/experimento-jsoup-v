private AttributeValue consumeAttributeValue(TokenQueue tq, boolean web) {
    return consumeAttributeValueInternal(tq, web, false);
}

private AttributeValue consumeAttributeValueInternal(TokenQueue tq, boolean web, boolean extended) {
    tq.consumeWhitespace();
    boolean quoted = tq.matches('\'') || tq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extended && !quoted) {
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
        value = out.toString();
    } else {
        Validate.isFalse(tq.isEmpty(), "Attribute value expected");
        value = tq.consumeCssValue();
        boolean separated = tq.consumeWhitespace();
        if (!tq.isEmpty()) {
            Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
            String name = tq.consumeCssIdentifier();
            flag = attributeCase(name);
            Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
            tq.consumeWhitespace();
        }
    }
    Validate.isTrue(tq.isEmpty(), "Unexpected token after attribute value");
    return new AttributeValue(value, flag);
}

private AttributeValue parseAttributeValue(TokenQueue tq, boolean web) {
    return parseAttributeValueInternal(tq, web, false);
}

private AttributeValue parseAttributeValueInternal(TokenQueue tq, boolean web, boolean extended) {
    if (tq.matches('\'') || tq.matches('"')) {
        return new AttributeValue(tq.consumeQuoted(), CaseSensitivity.Default);
    } else if (extended) {
        return consumeAttributeValueInternal(tq, web, true);
    } else {
        return consumeAttributeValueInternal(tq, web, false);
    }
}