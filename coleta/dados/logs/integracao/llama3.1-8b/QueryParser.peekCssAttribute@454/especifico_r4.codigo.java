private static AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean quoted = cq.matches('\'') || cq.matches('"');
    String value;
    CaseSensitivity flag = CaseSensitivity.Default;
    if (extendedValues && !quoted) {
        return consumeAttributeValueExtended(cq, flag);
    } else {
        return consumeAttributeValueQuoted(cq, flag);
    }
}

private static AttributeValue consumeAttributeValueExtended(TokenQueue cq, CaseSensitivity flag) {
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

private static AttributeValue consumeAttributeValueQuoted(TokenQueue cq, CaseSensitivity flag) {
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
    Validate.isTrue(cq.isEmpty(), "Unexpected token after attribute value");
    return new AttributeValue(value, flag);
}

private static Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean prefix = cq.matchChomp('^');
    if (prefix && cq.isEmpty()) return new Evaluator.AttributeStarting("");
    String key = consumeAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
    cq.consumeWhitespace();
    if (cq.isEmpty()) return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*") ?
        new Evaluator.AttributeStarting("") : new Evaluator.Attribute(key);
    Validate.isFalse(prefix || key.equals("*"), "Attribute value comparison requires an attribute name");
    AttributeOperator operator = null;
    for (AttributeOperator candidate : AttributeOperators) {
        if (cq.matchChomp(candidate.symbol)) { operator = candidate; break; }
    }
    Validate.notNull(operator, "Attribute operator expected");
    AttributeValue operand = consumeAttributeValue(cq, extendedValues);
    String value = operand.value;
    CaseSensitivity flag = operand.flag;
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

private static AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    return consumeAttributeValueExtended(cq, CaseSensitivity.Default);
}

private static AttributeValue consumeAttributeValueExtended(TokenQueue cq, CaseSensitivity flag) {
    if (extendedValues && !tq.matches('\'') && !tq.matches('"')) {
        return consumeAttributeValueExtended(cq, flag);
    } else {
        return consumeAttributeValueQuoted(cq, flag);
    }
}

private static AttributeValue consumeAttributeValueQuoted(TokenQueue cq, CaseSensitivity flag) {
    // ...
}

static String peekCssAttribute(String query, int offset, boolean extendedValues) {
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