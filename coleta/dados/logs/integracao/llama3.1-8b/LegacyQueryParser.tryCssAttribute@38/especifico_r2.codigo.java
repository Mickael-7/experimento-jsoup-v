/**
 * Tries CSS case flags or {@code |=}, leaving the query untouched if legacy parsing is needed.
 */
private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    String attribute;
    try {
        attribute = QueryParser.peekCssAttribute(query, tq.pos(), false);
    } catch (Selector.SelectorParseException e) {
        return null; // raw regexes may contain delimiters that aren't balanced CSS
    }
    return parseCssAttribute(attribute, tq, query);
}

private static boolean isDashPrefix(String attribute) {
    return attribute.matches("|=");
}

private static boolean isMatchingAnyFlag(String attribute) {
    return attribute.matches("~=");
}

private static boolean hasAttributeFlag(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute);
}

private static boolean hasCaseFlag(String attribute) {
    return LegacyMatching.hasCaseFlag(attribute);
}

private static @Nullable Evaluator parseCssAttribute(String attribute, TokenQueue tq, String query) {
    if (isMatchingAnyFlag(attribute)) return null;

    if (isDashPrefix(attribute)) {
        try (TokenQueue css = new TokenQueue(attribute)) {
            return parseCssAttributeWithDashPrefix(css, query);
        }
    } else if (hasCaseFlag(attribute)) {
        try (TokenQueue css = new TokenQueue(attribute)) {
            return parseCssAttributeWithCaseFlag(css, query);
        }
    } else {
        return null;
    }
}

private static @Nullable Evaluator parseCssAttributeWithDashPrefix(TokenQueue css, String query) {
    try {
        Evaluator eval = QueryParser.cssAttribute(css, false);
        if (eval instanceof Evaluator.AttributeKeyPair &&
            ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
            QueryParser.consumeAttribute(tq, attribute);
            return eval;
        }
        // [attr= i] has no flag; preserve the leading space in its legacy value
    } catch (IllegalArgumentException e) {
        return null;
    }
    return null;
}

private static @Nullable Evaluator parseCssAttributeWithCaseFlag(TokenQueue css, String query) {
    try {
        Evaluator eval = QueryParser.cssAttribute(css, false);
        QueryParser.consumeAttribute(tq, attribute);
        return eval;
    } catch (IllegalArgumentException e) {
        return null;
    }
}