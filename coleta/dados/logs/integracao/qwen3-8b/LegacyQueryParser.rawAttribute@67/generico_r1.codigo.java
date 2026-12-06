private static Evaluator rawAttribute(TokenQueue cq, String query) {
    String key = consumeAttributeName(cq);
    key = trimAsciiWhitespace(key);
    Validate.notEmpty(key);
    Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
    cq.consumeWhitespace();
    
    final Evaluator eval;
    
    if (cq.isEmpty()) {
        if (key.startsWith("^")) {
            eval = new Evaluator.AttributeStarting(key.substring(1));
        } else if (key.equals("*")) { // any attribute
            eval = new Evaluator.AttributeStarting("");
        } else {
            eval = new Evaluator.Attribute(key);
        }
    } else {
        if (cq.matchChomp("=")) {
            eval = new Evaluator.AttributeWithValue(key, cq.remainder());
        } else if (cq.matchChomp("!=")) {
            eval = new Evaluator.AttributeWithValueNot(key, cq.remainder());
        } else if (cq.matchChomp("^=")) {
            eval = new Evaluator.AttributeWithValueStarting(key, cq.remainder());
        } else if (cq.matchChomp("$=")) {
            eval = new Evaluator.AttributeWithValueEnding(key, cq.remainder());
        } else if (cq.matchChomp("*=")) {
            eval = new Evaluator.AttributeWithValueContaining(key, cq.remainder());
        } else if (cq.matchChomp("~=")) {
            eval = new Evaluator.AttributeWithValueMatching(key, Regex.compile(cq.remainder()));
        } else {
            throw new Selector.SelectorParseException(
                "Could not parse attribute query '%s': unexpected token at '%s'", query, cq.remainder());
        }
    }
    return eval;
}

private static String consumeAttributeName(TokenQueue cq) {
    int pos = cq.pos();
    int end = cq.findNext(AttributeOperators);
    if (end == -1) {
        end = cq.length();
    }
    String key = cq.substring(pos, end);
    cq.advance(end - pos);
    return key;
}