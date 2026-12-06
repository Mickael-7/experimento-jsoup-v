private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    try {
        String attribute = QueryParser.peekCssAttribute(query, tq.pos(), false);
        if (attribute == null) return null;

        try (TokenQueue probe = new TokenQueue(attribute)) {
            return parseCssAttribute(probe, attribute);
        }
    } catch (Selector.SelectorParseException e) {
        return null; // raw regexes may contain delimiters that aren't balanced CSS
    }
}

private static @Nullable Evaluator parseCssAttribute(TokenQueue probe, String attribute) {
    probe.consumeToAny(AttributeOperators);
    boolean dashPrefix = probe.matches("|=");
    if (probe.matches("~=") || !(dashPrefix || LegacyMatching.hasAttributeFlag(attribute))) return null;

    try (TokenQueue css = new TokenQueue(attribute)) {
        Evaluator eval = QueryParser.cssAttribute(css, false);
        if (dashPrefix || eval instanceof Evaluator.AttributeKeyPair &&
                ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
            QueryParser.consumeAttribute(tq, attribute);
            return eval;
        }
        // [attr= i] has no flag; preserve the leading space in its legacy value
    } catch (IllegalArgumentException e) {
        if (dashPrefix) throw e;
        // a trailing i or s may be part of an unquoted legacy value
    }
    return null;
}