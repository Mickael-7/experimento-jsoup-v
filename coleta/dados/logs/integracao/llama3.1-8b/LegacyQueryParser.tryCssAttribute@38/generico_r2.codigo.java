/**
 * Tries CSS case flags or {@code |=}, leaving the query untouched if legacy parsing is needed.
 * 
 * @param tq Token queue
 * @param query Query string
 * @return Evaluator or null if legacy parsing is needed
 */
private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    String attribute = getCssAttribute(query, tq);
    if (attribute == null) {
        return null;
    }
    return parseCssAttribute(attribute);
}

private static String getCssAttribute(String query, TokenQueue tq) {
    try {
        return QueryParser.peekCssAttribute(query, tq.pos(), false);
    } catch (Selector.SelectorParseException e) {
        return null; // raw regexes may contain delimiters that aren't balanced CSS
    }
}

private static boolean isValidCssAttribute(String attribute) {
    try (TokenQueue probe = new TokenQueue(attribute)) {
        probe.consumeToAny(AttributeOperators);
        boolean dashPrefix = probe.matches("|=");
        if (probe.matches("~=") || !(dashPrefix || LegacyMatching.hasAttributeFlag(attribute))) {
            return false;
        }
    } catch (Exception e) {
        if (dashPrefix) {
            throw e;
        }
    }
    return true;
}

private static Evaluator parseCssAttribute(String attribute) {
    try (TokenQueue css = new TokenQueue(attribute)) {
        Evaluator eval = QueryParser.cssAttribute(css, false);
        if (isValidAttribute(eval)) {
            return eval;
        }
    } catch (IllegalArgumentException e) {
        return null;
    }
    return null;
}

private static boolean isValidAttribute(Evaluator eval) {
    if (eval instanceof Evaluator.AttributeKeyPair) {
        Evaluator.AttributeKeyPair attributeKeyPair = (Evaluator.AttributeKeyPair) eval;
        return attributeKeyPair.flag != CaseSensitivity.Default;
    }
    return false;
}