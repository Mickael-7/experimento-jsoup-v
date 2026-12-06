private Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean prefix = cq.matchChomp('^');
    if (prefix && cq.isEmpty()) {
        return new Evaluator.AttributeStarting("");
    }

    String key = consumeAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
    cq.consumeWhitespace();
    if (cq.isEmpty()) {
        return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*") ?
            new Evaluator.AttributeStarting("") : new Evaluator.Attribute(key);
    }

    Validate.isFalse(prefix || key.equals("*"), "Attribute value comparison requires an attribute name");

    if (cq.matchesAny(AttributeOperator.values())) {
        AttributeOperator operator = AttributeOperator.valueOf(cq.consumeCssIdentifier());
        Validate.notNull(operator, "Attribute operator expected");

        return switch (operator) {
            case Equals -> attributeValue(key, operator, extendedValues);
            case NotEquals -> attributeValue(key, operator, extendedValues);
            case StartsWith -> attributeValue(key, operator, extendedValues);
            case EndsWith -> attributeValue(key, operator, extendedValues);
            case Contains -> attributeValue(key, operator, extendedValues);
            case ContainsToken -> attributeValue(key, operator, extendedValues);
            case DashMatch -> attributeValue(key, operator, extendedValues);
            default -> throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        };
    } else {
        return attributeValue(key, null, extendedValues);
    }
}

private Evaluator attributeValue(String key, @Nullable AttributeOperator operator, boolean extendedValues) {
    cq.consumeWhitespace();
    Validate.isTrue(!cq.isEmpty(), "Unexpected token after attribute value");

    if (cq.matches('\'') || cq.matches('"')) {
        return attributeValueQuoted(key, operator, extendedValues);
    } else if (extendedValues) {
        return attributeValueExtended(key, operator, extendedValues);
    } else {
        return attributeValueSimple(key, operator, extendedValues);
    }
}

private Evaluator attributeValueQuoted(String key, @Nullable AttributeOperator operator, boolean extendedValues) {
    Validate.isTrue(cq.matches('\'') || cq.matches('"'), "Unexpected token after quoted attribute value");

    String value = cq.chompBalanced(cq.consume(), cq.consume());
    Validate.isTrue(!cq.isEmpty(), "Unexpected token after quoted attribute value");

    CaseSensitivity flag = attributeCase(key);

    return switch (operator) {
        case Equals -> new Evaluator.AttributeWithValue(key, value, flag);
        case NotEquals -> new Evaluator.AttributeWithValueNot(key, value, flag);
        case StartsWith -> new Evaluator.AttributeWithValueStarting(key, value, flag);
        case EndsWith -> new Evaluator.AttributeWithValueEnding(key, value, flag);
        case Contains -> new Evaluator.AttributeWithValueContaining(key, value, flag);
        case ContainsToken -> new Evaluator.AttributeWithValueContainingToken(key, value, flag);
        case DashMatch -> new Evaluator.AttributeWithValueDashPrefix(key, value, flag);
        default -> throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    };
}

private Evaluator attributeValueExtended(String key, boolean extendedValues, boolean quoted) {
    Validate.isTrue(!quoted, "Unexpected token after unquoted attribute value");

    StringBuilder out = new StringBuilder();
    String whitespace = "";
    while (!cq.isEmpty()) {
        String part = cq.consumeCssValue(true);
        StringBuilder nextWhitespace = new StringBuilder();
        while (cq.matchesWhitespace()) nextWhitespace.append(cq.consume());
        if (cq.isEmpty() && out.length() != 0) {
            CaseSensitivity nextFlag = attributeCase(part);
            if (nextFlag != CaseSensitivity.Default) {
                return attributeValue(key, null, extendedValues).withFlag(nextFlag);
            }
        } else {
            out.append(whitespace).append(part);
        }
        whitespace = nextWhitespace.toString();
    }

    return new Evaluator.AttributeWithValue(key, out.toString(), attributeCase(key));
}

private Evaluator attributeValueSimple(String key, @Nullable AttributeOperator operator, boolean extendedValues) {
    Validate.isTrue(!cq.isEmpty(), "Attribute value expected");

    String value = cq.consumeCssValue();
    boolean separated = cq.consumeWhitespace();
    Validate.isTrue(!cq.isEmpty(), "Attribute flag must follow a quoted value or whitespace");

    String name = cq.consumeCssIdentifier();
    Validate.isTrue(name.equals("i") || name.equals("s"), "Unknown attribute case flag: " + asciiLowerCase(name));

    CaseSensitivity flag = name.equals("i") ? CaseSensitivity.Insensitive : CaseSensitivity.Sensitive;

    return switch (operator) {
        case Equals -> new Evaluator.AttributeWithValue(key, value, flag);
        case NotEquals -> new Evaluator.AttributeWithValueNot(key, value, flag);
        case StartsWith -> new Evaluator.AttributeWithValueStarting(key, value, flag);
        case EndsWith -> new Evaluator.AttributeWithValueEnding(key, value, flag);
        case Contains -> new Evaluator.AttributeWithValueContaining(key, value, flag);
        case ContainsToken -> new Evaluator.AttributeWithValueContainingToken(key, value, flag);
        case DashMatch -> new Evaluator.AttributeWithValueDashPrefix(key, value, flag);
        default -> throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    };
}

private CaseSensitivity attributeCase(String value) {
    String name = asciiLowerCase(value);
    return name.equals("i") ? CaseSensitivity.Insensitive :
        name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
}