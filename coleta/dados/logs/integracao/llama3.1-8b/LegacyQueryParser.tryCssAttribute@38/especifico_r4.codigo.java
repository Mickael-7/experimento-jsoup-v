private static @Nullable Evaluator parseCssCaseFlags(TokenQueue tq, String query) {
    try {
        return QueryParser.cssAttribute(QueryParser.peekCssAttribute(query, tq.pos(), false));
    } catch (Selector.SelectorParseException e) {
        return null;
    }
}

private static @Nullable Evaluator parseCssAttributeWithOperator(TokenQueue tq, String query) {
    String attribute = QueryParser.peekCssAttribute(query, tq.pos(), false);
    try (TokenQueue probe = new TokenQueue(attribute)) {
        probe.consumeToAny(AttributeOperators);
        boolean dashPrefix = probe.matches("|=");
        if (probe.matches("~=") || !(dashPrefix || LegacyMatching.hasAttributeFlag(attribute))) return null;
        return parseCssAttribute(probe, query, dashPrefix);
    }
}

private static @Nullable Evaluator parseCssAttribute(TokenQueue css, String query, boolean dashPrefix) {
    try {
        Evaluator eval = QueryParser.cssAttribute(css);
        if (dashPrefix || eval instanceof Evaluator.AttributeKeyPair &&
            ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
            QueryParser.consumeAttribute(css, query);
            return eval;
        }
        // [attr= i] has no flag; preserve the leading space in its legacy value
    } catch (IllegalArgumentException e) {
        if (dashPrefix) throw e;
        // a trailing i or s may be part of an unquoted legacy value
    }
    return null;
}

private static boolean hasCssCaseFlags(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute);
}

private static boolean hasMatchingOperator(String attribute) {
    return attribute.matches("~=");
}

private static boolean hasDashPrefix(String attribute) {
    return attribute.matches("|=");
}

private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    String attribute = parseCssAttribute(query, tq);
    if (attribute != null) {
        try (TokenQueue css = new TokenQueue(attribute)) {
            if (hasCssCaseFlags(attribute)) {
                return parseCssCaseFlags(css, query);
            } else if (hasMatchingOperator(attribute)) {
                return null;
            } else if (hasDashPrefix(attribute)) {
                return parseCssAttributeWithOperator(css, query);
            } else {
                return parseCssAttribute(css, query, false);
            }
        }
    }
    return null;
}