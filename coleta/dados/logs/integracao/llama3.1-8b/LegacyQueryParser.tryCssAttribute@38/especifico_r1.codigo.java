private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
    // Extrair Função
    String attribute = parseAttribute(query, tq);

    // Decompor Condicional
    if (attribute == null) {
        return null;
    }

    // Substituir Condicional Aninhada por Cláusulas de Guarda
    try {
        // Cláusula de Guarda: probe.matches("|=")
        if (probeMatchesDashPrefix(attribute)) {
            // Cláusula de Guarda: probe.matches("~=") || !(probeMatchesDashPrefix(attribute) || LegacyMatching.hasAttributeFlag(attribute))
            if (probeMatchesTildeEquals(attribute) || !hasAttributeFlag(attribute)) {
                return null;
            }
        }
    } catch (Selector.SelectorParseException e) {
        // Cláusula de Guarda: e instanceof SelectorParseException
        return null;
    }

    // Extrair Função
    Evaluator eval = parseCssAttribute(attribute);

    // Decompor Condicional
    if (eval == null) {
        return null;
    }

    // Substituir Condicional Aninhada por Cláusulas de Guarda
    if (probeMatchesDashPrefix(attribute) || eval instanceof Evaluator.AttributeKeyPair && ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
        // Cláusula de Guarda: eval instanceof Evaluator.AttributeKeyPair && ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default
        QueryParser.consumeAttribute(tq, attribute);
        return eval;
    } else {
        // Cláusula de Guarda: e instanceof IllegalArgumentException
        return null;
    }
}

// Novos métodos
private static String parseAttribute(String query, TokenQueue tq) {
    try {
        return QueryParser.peekCssAttribute(query, tq.pos(), false);
    } catch (Selector.SelectorParseException e) {
        return null;
    }
}

private static boolean probeMatchesDashPrefix(String attribute) {
    try (TokenQueue probe = new TokenQueue(attribute)) {
        return probe.matches("|=");
    }
}

private static boolean probeMatchesTildeEquals(String attribute) {
    try (TokenQueue probe = new TokenQueue(attribute)) {
        return probe.matches("~=");
    }
}

private static boolean hasAttributeFlag(String attribute) {
    return LegacyMatching.hasAttributeFlag(attribute);
}

private static Evaluator parseCssAttribute(String attribute) {
    try (TokenQueue css = new TokenQueue(attribute)) {
        return QueryParser.cssAttribute(css, false);
    }
}