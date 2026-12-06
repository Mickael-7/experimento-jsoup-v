private static Evaluator rawAttribute(TokenQueue cq, String query) {
    String key = consumeAttributeOperator(cq);
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    cq.consumeWhitespace();

    final Evaluator eval;

    if (cq.isEmpty()) {
        if (key.startsWith("^"))
            eval = new Evaluator.AttributeStarting(key.substring(1));
        else if (key.equals("*")) // any attribute
            eval = new Evaluator.AttributeStarting("");
        else
            eval = new Evaluator.Attribute(key);
    } else {
        String operator = cq.consumeOperator();
        if (operator.equals("=")) {
            eval = new Evaluator.AttributeWithValue(key, cq.remainder());
        } else if (operator.equals("!=")) {
            eval = new Evaluator.AttributeWithValueNot(key, cq.remainder());
        } else if (operator.equals("^=")) {
            eval = new Evaluator.AttributeWithValueStarting(key, cq.remainder());
        } else if (operator.equals("$=")) {
            eval = new Evaluator.AttributeWithValueEnding(key, cq.remainder());
        } else if (operator.equals("*=")) {
            eval = new Evaluator.AttributeWithValueContaining(key, cq.remainder());
        } else if (operator.equals("~=")) {
            eval = new Evaluator.AttributeWithValueMatching(key, Regex.compile(cq.remainder()));
        } else {
            throw new Selector.SelectorParseException(
                "Could not parse attribute query '%s': unexpected operator '%s' at '%s'", query, operator, cq.remainder());
        }
    }
    return eval;
}

private static String consumeAttributeOperator(TokenQueue cq) {
    final String[] operators = AttributeOperators;
    for (String operator : operators) {
        if (cq.matches(operator)) {
            return cq.chomp(operator);
        }
    }
    throw new Selector.SelectorParseException("Could not parse attribute query: unexpected token at '%s'", cq.remainder());
}

private static String consumeOperator(TokenQueue cq) {
    return cq.chompOperator();
}