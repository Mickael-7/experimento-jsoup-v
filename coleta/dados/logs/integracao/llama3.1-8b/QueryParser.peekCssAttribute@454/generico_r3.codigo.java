private static String peekCssAttribute(String query, int offset, boolean extendedValues) {
    int start = offset + 1;
    char quote = 0;
    int depth = 1;
    StringBuilder attributeBuilder = new StringBuilder();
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
            return attributeBuilder.toString();
        }
        attributeBuilder.append(c);
    }
    throw new Selector.SelectorParseException("Did not find balanced marker at '%s'", query.substring(start));
}

static class AttributeParser {
    private final TokenQueue tokenQueue;

    AttributeParser(TokenQueue tokenQueue) {
        this.tokenQueue = tokenQueue;
    }

    String consumeAttributeName() {
        return consumeAttributeName("*", tokenQueue.consumeCssIdentifier());
    }

    String consumeAttributeName(String key) {
        if (tokenQueue.matchChomp(':')) {
            String local = tokenQueue.consumeCssIdentifier();
            Validate.isFalse(key.equals("abs") && local.isEmpty(), "Absolute attribute key must have a name");
            Validate.notEmpty(local, "Attribute name expected");
            key += ":" + local;
        }
        return key;
    }

    private String consumeAttributeValue(boolean extendedValues) {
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
                while (tokenQueue.matchesWhitespace()) nextWhitespace.append(tokenQueue.consume());
                CaseSensitivity nextFlag = attributeCase(part);
                if (tokenQueue.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default)
                    flag = nextFlag;
                else
                    out.append(whitespace).append(part);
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

    AttributeValue consumeAttributeValue() {
        return consumeAttributeValue(false);
    }

    AttributeValue consumeAttributeValueExtended() {
        return consumeAttributeValue(true);
    }

    private static CaseSensitivity attributeCase(String value) {
        String name = asciiLowerCase(value);
        return name.equals("i") ? CaseSensitivity.Insensitive :
            name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
    }

    static class AttributeValue {
        final String value;
        final CaseSensitivity flag;

        AttributeValue(String value, CaseSensitivity flag) {
            this.value = value;
            this.flag = flag;
        }
    }

    Evaluator cssAttribute() {
        tokenQueue.consumeWhitespace();
        boolean prefix = tokenQueue.matchChomp('^');
        if (prefix && tokenQueue.isEmpty()) return new Evaluator.AttributeStarting("");
        String key = consumeAttributeName();
        tokenQueue.consumeWhitespace();
        if (tokenQueue.isEmpty()) return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*") ?
            new Evaluator.AttributeStarting("") : new Evaluator.Attribute(key);
        Validate.isFalse(prefix || key.equals("*"), "Attribute value comparison requires an attribute name");
        AttributeOperator operator = null;
        for (AttributeOperator candidate : AttributeOperator.values()) {
            if (tokenQueue.matchChomp(candidate.symbol)) { operator = candidate; break; }
        }
        Validate.notNull(operator, "Attribute operator expected");
        AttributeValue operand = consumeAttributeValue();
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
}

// ...

private Evaluator byAttribute() {
    if (!web) return LegacyQueryParser.attribute(tq, query);
    String attribute = peekCssAttribute(query, tq.pos(), true);
    try (TokenQueue css = new TokenQueue(attribute)) {
        return new AttributeParser(css).cssAttribute();
    }
}