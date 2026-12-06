private static final class AttributeValue {
    final String value;
    final CaseSensitivity flag;

    AttributeValue(String value, CaseSensitivity flag) {
        this.value = value;
        this.flag = flag;
    }
}

private static final class Attribute {
    private final String key;
    private final AttributeOperator operator;
    private final AttributeValue value;

    Attribute(String key, AttributeOperator operator, AttributeValue value) {
        this.key = key;
        this.operator = operator;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public AttributeOperator getOperator() {
        return operator;
    }

    public AttributeValue getValue() {
        return value;
    }
}

private static Attribute parseAttribute(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean prefix = cq.matchChomp('^');
    if (prefix && cq.isEmpty()) return new Attribute("", AttributeOperator.Equals, new AttributeValue("", CaseSensitivity.Default));

    String key = consumeAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
    cq.consumeWhitespace();
    if (cq.isEmpty()) return prefix ? new Attribute(key, AttributeOperator.StartsWith, new AttributeValue("", CaseSensitivity.Default)) : key.equals("*") ?
        new Attribute(key, AttributeOperator.Equals, new AttributeValue("", CaseSensitivity.Default)) : new Attribute(key, AttributeOperator.Equals, new AttributeValue("", CaseSensitivity.Default));

    Validate.isFalse(prefix || key.equals("*"), "Attribute value comparison requires an attribute name");
    AttributeOperator operator = null;
    for (AttributeOperator candidate : AttributeOperator.values()) {
        if (cq.matchChomp(candidate.symbol)) { operator = candidate; break; }
    }
    Validate.notNull(operator, "Attribute operator expected");

    AttributeValue operand = parseAttributeValue(cq, extendedValues);
    String value = operand.value;
    CaseSensitivity flag = operand.flag;
    return new Attribute(key, operator, operand);
}

private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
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
        value = out.toString();
    } else {
        Validate.isFalse(cq.isEmpty(), "Attribute value expected");
        value = cq.consumeCssValue();
        boolean separated = cq.consumeWhitespace();
        if (!cq.isEmpty()) {
            Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
            String name = cq.consumeCssIdentifier();
            flag = attributeCase(name);
            Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
            cq.consumeWhitespace();
        }
    }
    Validate.isTrue(cq.isEmpty(), "Unexpected token after attribute value");
    return new AttributeValue(value, flag);
}

private static String peekCssAttribute(String query, int offset, boolean extendedValues) {
    int start = offset + 1;
    char quote = 0;
    int depth = 1;
    for (int pos = start; pos < query.length(); pos++) {
        char c = query.charAt(pos);
        if (c == '\\') {
            pos++;
            continue;
        }
        if (quote != 0) {
            if (c == quote) quote = 0;
        } else if (c == '\'' || c == '"') {
            quote = c;
        } else if (extendedValues && c == '[') {
            depth++; // preserve unquoted values such as http://[::1]/
        } else if (c == ']' && --depth == 0) {
            return query.substring(start, pos);
        }
    }
    throw new Selector.SelectorParseException("Did not find balanced marker at '%s'", query.substring(start));
}

private static Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    Attribute attribute = parseAttribute(cq, extendedValues);
    return attributeOperator(attribute);
}

private static Evaluator attributeOperator(Attribute attribute) {
    switch (attribute.getOperator()) {
        case Equals:
            return new Evaluator.AttributeWithValue(attribute.getKey(), attribute.getValue().value, attribute.getValue().flag);
        case NotEquals:
            return new Evaluator.AttributeWithValueNot(attribute.getKey(), attribute.getValue().value, attribute.getValue().flag);
        case StartsWith:
            return new Evaluator.AttributeWithValueStarting(attribute.getKey(), attribute.getValue().value, attribute.getValue().flag);
        case EndsWith:
            return new Evaluator.AttributeWithValueEnding(attribute.getKey(), attribute.getValue().value, attribute.getValue().flag);
        case Contains:
            return new Evaluator.AttributeWithValueContaining(attribute.getKey(), attribute.getValue().value, attribute.getValue().flag);
        case ContainsToken:
            return new Evaluator.AttributeWithValueContainingToken(attribute.getKey(), attribute.getValue().value, attribute.getValue().flag);
        case DashMatch:
            return new Evaluator.AttributeWithValueDashPrefix(attribute.getKey(), attribute.getValue().value, attribute.getValue().flag);
        default:
            throw new IllegalArgumentException("Unknown attribute operator: " + attribute.getOperator());
    }
}