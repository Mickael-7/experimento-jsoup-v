/**
 * Parses legacy attribute names and values without decoding CSS escapes.
 */
private static Evaluator parseAttributeName(TokenQueue cq, String query) {
    String key = cq.consumeToAny(AttributeOperators); // eq, not, start, end, contain, match, (no val)
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    return new Evaluator.Attribute(key);
}

private static Evaluator parseAttributeValue(TokenQueue cq, String query) {
    if (cq.isEmpty()) {
        throw new Selector.SelectorParseException("Missing attribute value");
    }
    if (cq.matchChomp('='))
        return new Evaluator.AttributeWithValue(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("!="))
        return new Evaluator.AttributeWithValueNot(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("^="))
        return new Evaluator.AttributeWithValueStarting(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("$="))
        return new Evaluator.AttributeWithValueEnding(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("*="))
        return new Evaluator.AttributeWithValueContaining(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("~="))
        return new Evaluator.AttributeWithValueMatching(cq.consumeToAny(AttributeOperators), Regex.compile(cq.remainder()));
    else
        throw new Selector.SelectorParseException(
            "Could not parse attribute query '%s': unexpected token at '%s'", query, cq.remainder());
}

private static Evaluator rawAttribute(TokenQueue cq, String query) {
    Evaluator eval;
    String key = cq.consumeToAny(AttributeOperators); // eq, not, start, end, contain, match, (no val)
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    cq.consumeWhitespace();
    if (cq.isEmpty()) {
        if (key.startsWith("^"))
            eval = new Evaluator.AttributeStarting(key.substring(1));
        else if (key.equals("*")) // any attribute
            eval = new Evaluator.AttributeStarting("");
        else
            eval = parseAttributeName(cq, query);
    } else {
        eval = parseAttributeValue(cq, query);
    }
    return eval;
}

/**
 * Parses legacy attribute selectors in a specific mode.
 */
private static boolean isAnyAttribute(TokenQueue cq) {
    String key = cq.consumeToAny(AttributeOperators); // eq, not, start, end, contain, match, (no val)
    key = trimAsciiWhitespace(key);
    return key.equals("*");
}

private static boolean isAttributeStartingWithCaret(TokenQueue cq) {
    return cq.peek().startsWith("^");
}

private static boolean hasAttributeFlag(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute);
}

private static boolean isCssCaseFlag(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute) || attribute.equals("|=");
}

private static Evaluator parseAttributeName(TokenQueue cq, String query) {
    String key = cq.consumeToAny(AttributeOperators); // eq, not, start, end, contain, match, (no val)
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    if (isAnyAttribute(cq)) {
        return new Evaluator.AttributeStarting("");
    } else if (isAttributeStartingWithCaret(cq)) {
        return new Evaluator.AttributeStarting(key.substring(1));
    } else {
        return new Evaluator.Attribute(key);
    }
}

private static Evaluator parseAttributeValue(TokenQueue cq, String query) {
    if (cq.isEmpty()) {
        throw new Selector.SelectorParseException("Missing attribute value");
    }
    if (cq.matchChomp('='))
        return new Evaluator.AttributeWithValue(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("!="))
        return new Evaluator.AttributeWithValueNot(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("^="))
        return new Evaluator.AttributeWithValueStarting(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("$="))
        return new Evaluator.AttributeWithValueEnding(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("*="))
        return new Evaluator.AttributeWithValueContaining(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("~="))
        return new Evaluator.AttributeWithValueMatching(cq.consumeToAny(AttributeOperators), Regex.compile(cq.remainder()));
    else
        throw new Selector.SelectorParseException(
            "Could not parse attribute query '%s': unexpected token at '%s'", query, cq.remainder());
}

private static Evaluator rawAttribute(TokenQueue cq, String query) {
    Evaluator eval;
    String key = cq.consumeToAny(AttributeOperators); // eq, not, start, end, contain, match, (no val)
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    cq.consumeWhitespace();
    if (cq.isEmpty()) {
        eval = parseAttributeName(cq, query);
    } else {
        eval = parseAttributeValue(cq, query);
    }
    return eval;
}

private static Evaluator parseAttributeName(TokenQueue cq, String query) {
    String key = cq.consumeToAny(AttributeOperators); // eq, not, start, end, contain, match, (no val)
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    if (isAnyAttribute(cq)) {
        return new Evaluator.AttributeStarting("");
    } else if (isAttributeStartingWithCaret(cq)) {
        return new Evaluator.AttributeStarting(key.substring(1));
    } else {
        return new Evaluator.Attribute(key);
    }
}

private static Evaluator parseAttributeValue(TokenQueue cq, String query) {
    if (cq.isEmpty()) {
        throw new Selector.SelectorParseException("Missing attribute value");
    }
    if (isCssCaseFlag(cq.peek())) {
        if (hasAttributeFlag(cq.peek())) {
            return parseAttributeValueWithFlag(cq, query);
        } else {
            return parseAttributeValueWithoutFlag(cq, query);
        }
    } else {
        return parseAttributeValueWithoutCssFlag(cq, query);
    }
}

private static Evaluator parseAttributeValueWithFlag(TokenQueue cq, String query) {
    if (cq.matchChomp('='))
        return new Evaluator.AttributeWithValue(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("!="))
        return new Evaluator.AttributeWithValueNot(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("^="))
        return new Evaluator.AttributeWithValueStarting(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("$="))
        return new Evaluator.AttributeWithValueEnding(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("*="))
        return new Evaluator.AttributeWithValueContaining(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("~="))
        return new Evaluator.AttributeWithValueMatching(cq.consumeToAny(AttributeOperators), Regex.compile(cq.remainder()));
    else
        throw new Selector.SelectorParseException(
            "Could not parse attribute query '%s': unexpected token at '%s'", query, cq.remainder());
}

private static Evaluator parseAttributeValueWithoutFlag(TokenQueue cq, String query) {
    if (cq.matchChomp('='))
        return new Evaluator.AttributeWithValue(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("!="))
        return new Evaluator.AttributeWithValueNot(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("^="))
        return new Evaluator.AttributeWithValueStarting(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("$="))
        return new Evaluator.AttributeWithValueEnding(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("*="))
        return new Evaluator.AttributeWithValueContaining(cq.consumeToAny(AttributeOperators), cq.remainder());
    else if (cq.matchChomp("~="))
        return new Evaluator.AttributeWithValueMatching(cq.consumeToAny(AttributeOperators), Regex.compile(cq.remainder()));
    else
        throw new Selector.SelectorParseException(
            "Could not parse attribute query '%s': unexpected token at '%s'", query, cq.remainder());
}

private static Evaluator parseAttributeValueWithoutCssFlag(TokenQueue cq, String query) {
    if (cq.matchChomp('='))
        return new Evaluator.AttributeWithValue(cq.consumeToAny(AttributeOperators), cq.remainder());
    else