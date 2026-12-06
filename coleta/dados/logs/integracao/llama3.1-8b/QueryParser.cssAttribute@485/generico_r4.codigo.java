// Novo método para consumir o atributo
private static String consumeAttributeName(TokenQueue cq) {
    Validate.notEmpty(cq.consumeCssIdentifier(), "Attribute name expected");
    return cq.consumeWhitespace() ? cq.consumeCssIdentifier() : "*";
}

// Novo método para consumir o valor do atributo
private static String consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
    Validate.isTrue(cq.matches('\'') || cq.matches('"'), "Attribute value must be quoted");
    return cq.chompBalancedRemainder(cq.matches('\'') ? '\'' : '"', cq.matches('\'') ? '\'' : '"');
}

// Novo método para criar o atributo
private static AttributeValue createAttributeValue(String key, String value, CaseSensitivity flag) {
    return new AttributeValue(value, flag);
}

// Novo método para criar a combinação do atributo
private static Evaluator createAttributeEvaluator(String key, String value, CaseSensitivity flag) {
    return key.equals("*")
        ? new Evaluator.AttributeStarting(value)
        : new Evaluator.Attribute(key, createAttributeValue(key, value, flag));
}

// Novo método para consumir a combinação do atributo
private static AttributeOperator getAttributeOperator(TokenQueue cq) {
    Validate.isTrue(cq.matchesAny(AttributeOperator.values()));
    return AttributeOperator.valueOf(cq.consume().toString());
}

// Refatorado do método cssAttribute
static Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
    cq.consumeWhitespace();
    boolean prefix = cq.matchChomp('^');
    if (prefix && cq.isEmpty()) return new Evaluator.AttributeStarting("");

    String key = consumeAttributeName(cq);
    cq.consumeWhitespace();
    if (cq.isEmpty()) return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*")
        ? new Evaluator.AttributeStarting("")
        : new Evaluator.Attribute(key);

    AttributeOperator operator = getAttributeOperator(cq);
    String value = consumeAttributeValue(cq, extendedValues);
    CaseSensitivity flag = extendedValues ? attributeCase(value) : CaseSensitivity.Default;
    return createAttributeEvaluator(key, value, flag);
}