private static boolean isCssCaseFlag(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute);
}

private static boolean hasDashPrefix(String attribute) {
    return attribute.contains("|=");
}

private static boolean hasCssAttributeFlag(String attribute) {
    return attribute.equals("~=");
}

private static boolean isLegacyAttribute(String attribute) {
    return !isCssCaseFlag(attribute) && !hasCssAttributeFlag(attribute);
}

private static boolean isValidLegacyAttribute(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute) || (attribute.contains("|=") && !hasCssAttributeFlag(attribute));
}

private static boolean isCssAttribute(String attribute) {
    return isCssCaseFlag(attribute) || hasCssAttributeFlag(attribute);
}

private static @Nullable Evaluator parseCssAttribute(TokenQueue css, boolean dashPrefix) {
    Evaluator eval = QueryParser.cssAttribute(css, false);
    if (dashPrefix || eval instanceof Evaluator.AttributeKeyPair &&
        ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
        return eval;
    }
    return null;
}

private static @Nullable Evaluator tryCssAttributeInternal(TokenQueue tq, String query) {
    String attribute;
    try {
        attribute = QueryParser.peekCssAttribute(query, tq.pos(), false);
    } catch (Selector.SelectorParseException e) {
        return null; // raw regexes may contain delimiters that aren't balanced CSS
    }
    try (TokenQueue probe = new TokenQueue(attribute)) {
        probe.consumeToAny(AttributeOperators);
        if (hasCssAttributeFlag(attribute) || !isValidLegacyAttribute(attribute)) {
            return null;
        }

        try (TokenQueue css = new TokenQueue(attribute)) {
            return parseCssAttribute(css, hasDashPrefix(attribute));
        }
    }
    return null;
}

public static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    return tryCssAttributeInternal(tq, query);
}