public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                             boolean ignoreCase) {
    if (operator == AttributeOperator.NotEquals)
        return !matchesAttributeValue(actual, value, AttributeOperator.Equals, ignoreCase);
    if (actual == null) return false;
    if (ignoreCase) {
        actual = asciiLowerCase(actual);
        value = asciiLowerCase(value);
    }
    return operator.matches(actual, value);
}

public static class AttributeOperatorMatcher {
    private final AttributeOperator operator;

    public AttributeOperatorMatcher(AttributeOperator operator) {
        this.operator = operator;
    }

    public boolean matches(@Nullable String actual, String value) {
        if (operator == AttributeOperator.NotEquals)
            return !matchesAttributeValue(actual, value, AttributeOperator.Equals, false);
        switch (operator) {
            case Equals:
                return actual.equals(value);
            case StartsWith:
                return !value.isEmpty() && actual.startsWith(value);
            case EndsWith:
                return !value.isEmpty() && actual.endsWith(value);
            case Contains:
                return !value.isEmpty() && actual.contains(value);
            case DashMatch:
                return actual.equals(value) || actual.startsWith(value + "-");
            case ContainsToken:
                return matchesToken(actual, value, TokenCase.Sensitive);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }
}