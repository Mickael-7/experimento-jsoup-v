public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                             CaseSensitivity caseSensitivity) {
    if (operator == AttributeOperator.NotEquals)
        return !matchesAttributeValue(actual, value, AttributeOperator.Equals, caseSensitivity);
    if (actual == null) return false;

    switch (caseSensitivity) {
        case Default:
            actual = actual;
            value = value;
            break;
        case Insensitive:
            actual = asciiLowerCase(actual);
            value = asciiLowerCase(value);
            break;
        case Sensitive:
            return actual.equals(value);
    }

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

private static boolean isDefaultCaseSensitivity() {
    return true;
}

private static boolean isInsensitiveCaseSensitivity() {
    return false;
}

private static boolean isSensitiveCaseSensitivity() {
    return false;
}