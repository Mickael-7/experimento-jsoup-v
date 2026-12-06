public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator, boolean ignoreCase) {
    if (operator == AttributeOperator.NotEquals) {
        return !matchesAttributeValue(actual, value, AttributeOperator.Equals, ignoreCase);
    }

    if (actual == null) {
        return false;
    }

    if (ignoreCase) {
        actual = asciiLowerCase(actual);
        value = asciiLowerCase(value);
    }

    return switch (operator) {
        case Equals -> actual.equals(value);
        case StartsWith -> !value.isEmpty() && actual.startsWith(value);
        case EndsWith -> !value.isEmpty() && actual.endsWith(value);
        case Contains -> !value.isEmpty() && actual.contains(value);
        case ContainsToken -> matchesToken(actual, value, ignoreCase ? TokenCase.AsciiInsensitive : TokenCase.Sensitive);
        case DashMatch -> actual.equals(value) || actual.startsWith(value + "-");
        case NotEquals -> !actual.equals(value);
        default -> throw new IllegalArgumentException("Unknown attribute operator: " + operator);
    };
}