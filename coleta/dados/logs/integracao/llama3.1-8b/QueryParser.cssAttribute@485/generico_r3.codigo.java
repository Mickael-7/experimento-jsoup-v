private Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    Evaluator attributeEvaluator = parseAttribute(cq, extendedValues);
    return attributeEvaluator;
}

private Evaluator parseAttribute(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean prefix = cq.matchChomp('^');
    if (prefix && cq.isEmpty()) {
        return new Evaluator.AttributeStarting("");
    }
    String key = parseAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
    cq.consumeWhitespace();
    if (cq.isEmpty()) {
        return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*") ?
            new Evaluator.AttributeStarting("") : new Evaluator.Attribute(key);
    }
    Validate.isFalse(prefix || key.equals("*"), "Attribute value comparison requires an attribute name");
    AttributeOperator operator = parseOperator(cq);
    Validate.notNull(operator, "Attribute operator expected");
    AttributeValue attributeValue = parseAttributeValue(cq, extendedValues);
    String value = attributeValue.value;
    CaseSensitivity flag = attributeValue.flag;
    switch (operator) {
        case Equals:
            return new Evaluator.AttributeWithValue(key, value, flag);
        case NotEquals:
            return new Evaluator.AttributeWithValueNot(key, value, flag);
        case StartsWith:
            return new Evaluator.AttributeWithValueStarting(key, value, flag);
        case EndsWith:
            return new Evaluator.AttributeWithValueEnding(key, value, flag);
        case Contains:
            return new Evaluator.AttributeWithValueContaining(key, value, flag);
        case ContainsToken:
            return new Evaluator.AttributeWithValueContainingToken(key, value, flag);
        case DashMatch:
            return new Evaluator.AttributeWithValueDashPrefix(key, value, flag);
        default:
            throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    }
}

private AttributeOperator parseOperator(TokenQueue cq) {
    for (AttributeOperator candidate : AttributeOperators) {
        if (cq.matchChomp(candidate.symbol)) {
            return candidate;
        }
    }
    throw new Selector.SelectorParseException("Attribute operator expected");
}

private String parseAttributeName(TokenQueue cq, String key) {
    Validate.notEmpty(key, "Attribute name expected");
    if (cq.matchChomp(':')) {
        String local = cq.consumeCssIdentifier();
        Validate.isFalse(key.equals("abs") && local.isEmpty(), "Absolute attribute key must have a name");
        Validate.notEmpty(local, "Attribute name expected");
        key += ":" + local;
    }
    return key;
}

private AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues) {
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
            while (cq.matchesWhitespace()) {
                nextWhitespace.append(cq.consume());
            }
            CaseSensitivity nextFlag = attributeCase(part);
            if (cq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default) {
                flag = nextFlag;
            } else {
                out.append(whitespace).append(part);
            }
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

private AttributeOperator parseOperator(TokenQueue cq) {
    // ...
}

private String parseAttributeName(TokenQueue cq, String key) {
    // ...
}

private AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues) {
    // ...
}