private static Evaluator rawAttribute(TokenQueue cq, String query) {
    String key = parseKey(cq);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");

    final Evaluator eval;
    if (cq.isEmpty()) {
        eval = parseKeyOnly(key);
    } else {
        eval = parseKeyWithValue(key, cq.remainder());
    }

    return eval;
}

private static String parseKey(TokenQueue cq) {
    return trimAsciiWhitespace(cq.consumeToAny(AttributeOperators));
}

private static String parseKeyOnly(String key) {
    if (key.startsWith("^"))
        return new Evaluator.AttributeStarting(key.substring(1)).getKey();
    else if (key.equals("*")) // any attribute
        return new Evaluator.AttributeStarting("").getKey();
    else
        return new Evaluator.Attribute(key).getKey();
}

private static Evaluator parseKeyWithValue(String key, String value) {
    if (value.equals("=")) {
        return new Evaluator.Attribute(key);
    } else if (value.equals("!=")) {
        return new Evaluator.AttributeWithValueNot(key, value.substring(2));
    } else if (value.startsWith("^=")) {
        return new Evaluator.AttributeWithValueStarting(key, value.substring(2));
    } else if (value.startsWith("$=")) {
        return new Evaluator.AttributeWithValueEnding(key, value.substring(2));
    } else if (value.startsWith("*=")) {
        return new Evaluator.AttributeWithValueContaining(key, value.substring(2));
    } else if (value.startsWith("~=")) {
        return new Evaluator.AttributeWithValueMatching(key, Regex.compile(value.substring(2)));
    } else {
        throw new Selector.SelectorParseException(
            "Could not parse attribute query '%s': unexpected token at '%s'", key, value);
    }
}