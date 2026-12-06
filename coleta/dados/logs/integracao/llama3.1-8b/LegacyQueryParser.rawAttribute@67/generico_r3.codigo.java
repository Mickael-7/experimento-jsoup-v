private static Evaluator rawAttribute(TokenQueue cq, String query) {
    String key = consumeAny(cq, AttributeOperators); // eq, not, start, end, contain, match, (no val)
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    consumeWhitespace(cq);
    final Evaluator eval;

    if (cq.isEmpty()) {
        if (key.startsWith("^"))
            eval = parseStartingAttribute(key.substring(1));
        else if (key.equals("*")) // any attribute
            eval = parseAnyAttribute();
        else
            eval = parseAttribute(key);
    } else {
        if (cq.matchChomp('='))
            eval = parseAttributeValue(key, cq.remainder());
        else if (cq.matchChomp("!="))
            eval = parseAttributeValueNot(key, cq.remainder());
        else if (cq.matchChomp("^="))
            eval = parseAttributeValueStarting(key, cq.remainder());
        else if (cq.matchChomp("$="))
            eval = parseAttributeValueEnding(key, cq.remainder());
        else if (cq.matchChomp("*="))
            eval = parseAttributeValueContaining(key, cq.remainder());
        else if (cq.matchChomp("~="))
            eval = parseAttributeValueMatching(key, Regex.compile(cq.remainder()));
        else
            throw new Selector.SelectorParseException(
                "Could not parse attribute query '%s': unexpected token at '%s'", query, cq.remainder());
    }
    return eval;
}

private static String consumeAny(TokenQueue cq, String[] operators) {
    return cq.consumeToAny(operators);
}

private static void consumeWhitespace(TokenQueue cq) {
    cq.consumeWhitespace();
}

private static Evaluator parseAttribute(String key) {
    return new Evaluator.Attribute(key);
}

private static Evaluator parseStartingAttribute(String key) {
    return new Evaluator.AttributeStarting(key);
}

private static Evaluator parseAnyAttribute() {
    return new Evaluator.AttributeStarting("");
}

private static Evaluator parseAttributeValue(String key, String value) {
    return new Evaluator.AttributeWithValue(key, value);
}

private static Evaluator parseAttributeValueNot(String key, String value) {
    return new Evaluator.AttributeWithValueNot(key, value);
}

private static Evaluator parseAttributeValueStarting(String key, String value) {
    return new Evaluator.AttributeWithValueStarting(key, value);
}

private static Evaluator parseAttributeValueEnding(String key, String value) {
    return new Evaluator.AttributeWithValueEnding(key, value);
}

private static Evaluator parseAttributeValueContaining(String key, String value) {
    return new Evaluator.AttributeWithValueContaining(key, value);
}

private static Evaluator parseAttributeValueMatching(String key, String pattern) {
    return new Evaluator.AttributeWithValueMatching(key, pattern);
}