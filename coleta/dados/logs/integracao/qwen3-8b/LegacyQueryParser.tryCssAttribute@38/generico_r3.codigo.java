private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    String attribute;
    try {
        attribute = QueryParser.peekCssAttribute(query, tq.pos(), false);
    } catch (Selector.SelectorParseException e) {
        return null; // raw regexes may contain delimiters that aren't balanced CSS
    }

    if (attribute == null) {
        return null;
    }

    try (TokenQueue probe = new TokenQueue(attribute)) {
        probe.consumeToAny(AttributeOperators);
        boolean dashPrefix = probe.matches("|=");
        if (probe.matches("~=") || !(dashPrefix || LegacyMatching.hasAttributeFlag(attribute))) {
            return null;
        }

        try (TokenQueue css = new TokenQueue(attribute)) {
            Evaluator eval = QueryParser.cssAttribute(css, false);
            if (dashPrefix || eval instanceof Evaluator.AttributeKeyPair &&
                ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
                QueryParser.consumeAttribute(tq, attribute);
                return eval;
            }
            // [attr= i] has no flag; preserve the leading space in its legacy value
        } catch (IllegalArgumentException e) {
            if (dashPrefix) {
                throw e;
            }
            // a trailing i or s may be part of an unquoted legacy value
        }
    }
    return null;
}