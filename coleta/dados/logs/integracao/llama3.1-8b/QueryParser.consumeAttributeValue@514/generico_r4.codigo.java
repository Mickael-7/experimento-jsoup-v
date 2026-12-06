private AttributeValue consumeAttributeValue(TokenQueue tq, boolean extendedValues) {
    // Remove redundant whitespace consumption
    tq.consumeWhitespace();

    boolean quoted = tq.matches('\'') || tq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;

    if (extendedValues && !quoted) {
        // Parse the attribute value, allowing for whitespace between parts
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
        // Parse the attribute value, allowing for quotes or whitespace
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

    // Consume the remainder of the attribute value
    Validate.isTrue(tq.isEmpty(), "Unexpected token after attribute value");

    return new AttributeValue(value, flag);
}

private CaseSensitivity attributeCase(String value) {
    String name = asciiLowerCase(value);
    return name.equals("i") ? CaseSensitivity.Insensitive :
        name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
}

private static class AttributeValue {
    final String value;
    final CaseSensitivity flag;

    AttributeValue(String value, CaseSensitivity flag) {
        this.value = value;
        this.flag = flag;
    }
}