private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    String attribute = peekCssAttribute(tq, query);
    if (attribute == null) {
        return null;
    }

    try (TokenQueue probe = new TokenQueue(attribute)) {
        probe.consumeToAny(AttributeOperators);
        boolean dashPrefix = probe.matches("|=");
        if (probe.matches("~=") || !(dashPrefix || LegacyMatching.hasAttributeFlag(attribute))) {
            return null;
        }

        Evaluator eval = cssAttribute(probe, false);
        if (dashPrefix || eval instanceof Evaluator.AttributeKeyPair &&
            ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
            consumeAttribute(tq, attribute);
            return eval;
        }
        // [attr= i] has no flag; preserve the leading space in its legacy value
    } catch (IllegalArgumentException e) {
        if (dashPrefix) {
            throw e;
        }
        // a trailing i or s may be part of an unquoted legacy value
    }
    return null;
}

private static String peekCssAttribute(TokenQueue tq, String query) {
    try {
        return QueryParser.peekCssAttribute(query, tq.pos(), false);
    } catch (Selector.SelectorParseException e) {
        return null;
    }
}

private static Evaluator cssAttribute(TokenQueue css, boolean legacy) {
    if (css.isEmpty()) {
        throw new IllegalArgumentException("Empty attribute query");
    }

    String attribute = css.remainder();
    if (css.matchChomp("=")) {
        return new Evaluator.Attribute(attribute);
    } else if (css.matchChomp("!=")) {
        return new Evaluator.AttributeNot(attribute);
    } else if (css.matchChomp("^=")) {
        return new Evaluator.AttributeStarting(attribute);
    } else if (css.matchChomp("$=")) {
        return new Evaluator.AttributeEnding(attribute);
    } else if (css.matchChomp("*=")) {
        return new Evaluator.AttributeContaining(attribute);
    } else if (css.matchChomp("~=")) {
        return new Evaluator.AttributeMatching(attribute, Regex.compile(css.remainder()));
    } else {
        throw new Selector.SelectorParseException(
            "Could not parse attribute query '%s': unexpected token at '%s'", attribute, css.remainder());
    }
}