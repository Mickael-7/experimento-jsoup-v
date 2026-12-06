private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    String attribute = getAttribute(query, tq.pos(), false);
    if (attribute == null) return null;
    
    try (TokenQueue probe = new TokenQueue(attribute)) {
        if (!consumeCssOperator(probe, "|=")) return null;
        if (!probe.matches("~=")) return null;
        if (!hasAttributeFlag(attribute)) return null;

        try (TokenQueue css = new TokenQueue(attribute)) {
            Evaluator eval = QueryParser.cssAttribute(css, false);
            if (eval instanceof Evaluator.AttributeKeyPair &&
                ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
                QueryParser.consumeAttribute(tq, attribute);
                return eval;
            }
        }
    }
    return null;
}

private static String getAttribute(String query, int pos, boolean peek) {
    try {
        return QueryParser.peekCssAttribute(query, pos, peek);
    } catch (Selector.SelectorParseException e) {
        return null; // raw regexes may contain delimiters that aren't balanced CSS
    }
}

private static boolean consumeCssOperator(TokenQueue probe, String operator) {
    probe.consumeToAny(AttributeOperators);
    return probe.matches(operator);
}

private static boolean hasAttributeFlag(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute);
}