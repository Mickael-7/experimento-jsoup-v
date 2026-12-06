private Evaluator cssNthChild(boolean last, boolean ofType) {
    String arg = asciiLowerCase(trimAsciiWhitespace(consumeParens())); 
    final int step, offset;
    if ("odd".equals(arg)) {
        step = 2;
        offset = 1;
    } else if ("even".equals(arg)) {
        step = 2;
        offset = 0;
    } else {
        final Matcher matcher = NthStepOffset.matcher(arg);
        if (matcher.matches()) {
            step = matcher.group(1) != null ? Integer.parseInt(matcher.group(1).replaceFirst("^\\+", "")) : 1;
            offset = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;
        } else {
            final Matcher offsetMatcher = NthOffset.matcher(arg);
            if (offsetMatcher.matches()) {
                offset = Integer.parseInt(offsetMatcher.group().replaceFirst("^\\+", ""));
                step = 0;
            } else {
                throw new Selector.SelectorParseException("Could not parse nth-index '%s': unexpected format", arg);
            }
        }
    }

    return ofType
        ? (last ? new Evaluator.IsNthLastOfType(step, offset) : new Evaluator.IsNthOfType(step, offset))
        : (last ? new Evaluator.IsNthLastChild(step, offset) : new Evaluator.IsNthChild(step, offset));
}

private static final Pattern NthStepOffset = Pattern.compile("(([+-])?(\\d+)?)n(\\s*([+-])?\\s*\\d+)?", Pattern.CASE_INSENSITIVE);
private static final Pattern NthOffset = Pattern.compile("([+-])?(\\d+)");

private static final class AttributeValue {
    final String value;
    final CaseSensitivity flag;

    AttributeValue(String value, CaseSensitivity flag) {
        this.value = value;
        this.flag = flag;
    }
}

private static CaseSensitivity attributeCase(String value) {
    String name = asciiLowerCase(value);
    return name.equals("i") ? CaseSensitivity.Insensitive :
        name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
}

private static final class AttributeOperator {
    final String symbol;
    final String text;

    AttributeOperator(String symbol, String text) {
        this.symbol = symbol;
        this.text = text;
    }
}

private static final AttributeOperator[] AttributeOperators = {
    new AttributeOperator("=", "Equals"),
    new AttributeOperator("!=", "NotEquals"),
    new AttributeOperator("^", "StartsWith"),
    new AttributeOperator("$", "EndsWith"),
    new AttributeOperator("*", "Contains"),
    new AttributeOperator("~", "ContainsToken"),
    new AttributeOperator("--", "DashMatch")
};

private static final class Attribute {
    final String key;
    final AttributeOperator operator;
    final String value;
    final CaseSensitivity flag;

    Attribute(String key, AttributeOperator operator, String value, CaseSensitivity flag) {
        this.key = key;
        this.operator = operator;
        this.value = value;
        this.flag = flag;
    }

    static Attribute parse(TokenQueue tq, String attribute, boolean extendedValues) {
        AttributeOperator operator = null;
        for (AttributeOperator candidate : AttributeOperators) {
            if (tq.matchChomp(candidate.symbol)) { operator = candidate; break; }
        }
        Validate.notNull(operator, "Attribute operator expected");
        AttributeValue operand = consumeAttributeValue(tq, extendedValues);
        String value = operand.value;
        CaseSensitivity flag = operand.flag;
        return new Attribute(attribute, operator, value, flag);
    }
}

private static AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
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

private static String consumeAttributeName(TokenQueue cq, String key) {
    Validate.notEmpty(key, "Attribute name expected");
    if (cq.matchChomp(':')) {
        String local = cq.consumeCssIdentifier();
        Validate.isFalse(key.equals("abs") && local.isEmpty(), "Absolute attribute key must have a name");
        Validate.notEmpty(local, "Attribute name expected");
        key += ":" + local;
    }
    return key;
}

private static String consumeParens() {
    Validate.isTrue(tq.matches('('), "Expected '(' in query '" + query + "'");
    return tq.chompBalanced('(', ')');
}

private static int consumeIndex() {
    String index = consumeParens().trim();
    Validate.isTrue(StringUtil.isNumeric(index), "Index must be numeric");
    return Integer.parseInt(index);
}

private static Regex consumeRegex(String pseudo) {
    String regex = consumeParens();
    Validate.notEmpty(regex, pseudo + "(regex) query must not be empty");
    return Regex.compile(regex);
}