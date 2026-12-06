/**
 * Matches an attribute value, optionally ignoring ASCII case.
 */
public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                             CaseSensitivity caseSensitivity) {
    if (operator == AttributeOperator.NotEquals)
        return !matchesAttributeValue(actual, value, AttributeOperator.Equals, caseSensitivity);

    if (actual == null) return false;

    boolean ignoreCase = caseSensitivity == CaseSensitivity.Insensitive;
    if (ignoreCase) {
        actual = asciiLowerCase(actual);
        value = asciiLowerCase(value);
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
            return matchesToken(actual, value, getCaseSensitivity(caseSensitivity));
        default:
            throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    }
}

private static TokenCase getCaseSensitivity(CaseSensitivity caseSensitivity) {
    switch (caseSensitivity) {
        case Sensitive:
            return TokenCase.Sensitive;
        case Insensitive:
            return TokenCase.AsciiInsensitive;
        case Default:
        default:
            return TokenCase.Sensitive;
    }
}