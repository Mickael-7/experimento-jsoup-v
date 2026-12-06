private Evaluator cssAttribute(TokenQueue tokenQueue, boolean extendedValues) {
    tokenQueue.consumeWhitespace();
    boolean prefix = tokenQueue.matchChomp('^');
    if (prefix && tokenQueue.isEmpty()) {
        return new Evaluator.AttributeStarting("");
    }
    String attribute = consumeAttributeName(tokenQueue, tokenQueue.matchChomp('*') ? "*" : tokenQueue.consumeCssIdentifier());
    tokenQueue.consumeWhitespace();
    if (tokenQueue.isEmpty()) {
        return prefix ? new Evaluator.AttributeStarting(attribute) : attribute.equals("*") ?
            new Evaluator.AttributeStarting("") : new Evaluator.Attribute(attribute);
    }
    Validate.isFalse(prefix || attribute.equals("*"), "Attribute value comparison requires an attribute name");
    AttributeOperator attributeOperator = getAttributeOperator(tokenQueue);
    Validate.notNull(attributeOperator, "Attribute operator expected");
    AttributeValue attributeValue = consumeAttributeValue(tokenQueue, extendedValues);
    String value = attributeValue.value;
    CaseSensitivity flag = attributeValue.flag;
    switch (attributeOperator) {
        case Equals:
            return new Evaluator.AttributeWithValue(attribute, value, flag);
        case NotEquals:
            return new Evaluator.AttributeWithValueNot(attribute, value, flag);
        case StartsWith:
            return new Evaluator.AttributeWithValueStarting(attribute, value, flag);
        case EndsWith:
            return new Evaluator.AttributeWithValueEnding(attribute, value, flag);
        case Contains:
            return new Evaluator.AttributeWithValueContaining(attribute, value, flag);
        case ContainsToken:
            return new Evaluator.AttributeWithValueContainingToken(attribute, value, flag);
        case DashMatch:
            return new Evaluator.AttributeWithValueDashPrefix(attribute, value, flag);
        default:
            throw new IllegalArgumentException("Unknown attribute operator: " + attributeOperator);
    }
}

private AttributeOperator getAttributeOperator(TokenQueue tokenQueue) {
    for (AttributeOperator candidate : AttributeOperator.values()) {
        if (tokenQueue.matchChomp(candidate.symbol)) {
            return candidate;
        }
    }
    throw new IllegalArgumentException("Attribute operator expected");
}

private AttributeValue consumeAttributeValue(TokenQueue tokenQueue, boolean extendedValues) {
    tokenQueue.consumeWhitespace();
    boolean quoted = tokenQueue.matches('\'') || tokenQueue.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        StringBuilder out = new StringBuilder();
        String whitespace = "";
        while (!tokenQueue.isEmpty()) {
            String part = tokenQueue.consumeCssValue(true);
            StringBuilder nextWhitespace = new StringBuilder();
            while (tokenQueue.matchesWhitespace()) {
                nextWhitespace.append(tokenQueue.consume());
            }
            CaseSensitivity nextFlag = attributeCase(part);
            if (tokenQueue.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default) {
                flag = nextFlag;
            } else {
                out.append(whitespace).append(part);
            }
            whitespace = nextWhitespace.toString();
        }
        value = out.toString();
    } else {
        Validate.isFalse(tokenQueue.isEmpty(), "Attribute value expected");
        value = tokenQueue.consumeCssValue();
        boolean separated = tokenQueue.consumeWhitespace();
        if (!tokenQueue.isEmpty()) {
            Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
            String name = tokenQueue.consumeCssIdentifier();
            flag = attributeCase(name);
            Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
            tokenQueue.consumeWhitespace();
        }
    }
    Validate.isTrue(tokenQueue.isEmpty(), "Unexpected token after attribute value");
    return new AttributeValue(value, flag);
}

private AttributeOperator getAttributeOperator(TokenQueue tokenQueue) {
    for (AttributeOperator candidate : AttributeOperator.values()) {
        if (tokenQueue.matchChomp(candidate.symbol)) {
            return candidate;
        }
    }
    throw new IllegalArgumentException("Attribute operator expected");
}

private AttributeValue consumeAttributeValue(TokenQueue tokenQueue, boolean extendedValues) {
    // ...
}

private CaseSensitivity attributeCase(String value) {
    String name = asciiLowerCase(value);
    return name.equals("i") ? CaseSensitivity.Insensitive :
        name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
}