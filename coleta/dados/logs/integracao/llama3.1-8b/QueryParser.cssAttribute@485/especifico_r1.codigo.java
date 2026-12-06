private Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    return attributeEvaluator(cq, extendedValues, AttributeOperator.Equals);
}

private Evaluator attributeEvaluator(TokenQueue cq, boolean extendedValues, AttributeOperator operator) {
    Validate.isFalse(cq.isEmpty(), "Attribute name expected");
    String key = consumeAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
    Validate.notEmpty(key, "Attribute name expected");
    if (cq.matchChomp(':')) {
        String local = cq.consumeCssIdentifier();
        Validate.isFalse(key.equals("abs") && local.isEmpty(), "Absolute attribute key must have a name");
        Validate.notEmpty(local, "Attribute name expected");
        key += ":" + local;
    }
    return parseAttributeValue(key, cq, operator, extendedValues);
}

private Evaluator parseAttributeValue(String key, TokenQueue cq, AttributeOperator operator, boolean extendedValues) {
    Validate.isTrue(cq.matchChomp(operator.symbol), "Attribute operator expected");
    AttributeValue value = consumeAttributeValue(cq, extendedValues);
    return new Evaluator.AttributeWithValue(key, value.value, value.flag, operator);
}

private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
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

private Evaluator attributeWithValue(AttributeOperator operator, String key, String value, CaseSensitivity flag) {
    switch (operator) {
        case Equals: return new Evaluator.AttributeWithValue(key, value, flag);
        case NotEquals: return new Evaluator.AttributeWithValueNot(key, value, flag);
        case StartsWith: return new Evaluator.AttributeWithValueStarting(key, value, flag);
        case EndsWith: return new Evaluator.AttributeWithValueEnding(key, value, flag);
        case Contains: return new Evaluator.AttributeWithValueContaining(key, value, flag);
        case ContainsToken: return new Evaluator.AttributeWithValueContainingToken(key, value, flag);
        case DashMatch: return new Evaluator.AttributeWithValueDashPrefix(key, value, flag);
        default: throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    }
}