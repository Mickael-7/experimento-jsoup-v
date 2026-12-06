    /**
     Matches an attribute value, optionally ignoring ASCII case.
     */
    public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                                boolean ignoreCase) {
        if (operator == AttributeOperator.NotEquals) {
            return !matchesAttributeValue(actual, value, AttributeOperator.Equals, ignoreCase);
        }
        if (actual == null) {
            return false;
        }

        // Apply case sensitivity
        String normalizedActual = ignoreCase ? asciiLowerCase(actual) : actual;
        String normalizedValue = ignoreCase ? asciiLowerCase(value) : value;

        switch (operator) {
            case Equals:
                return normalizedActual.equals(normalizedValue);
            case StartsWith:
                return !normalizedValue.isEmpty() && normalizedActual.startsWith(normalizedValue);
            case EndsWith:
                return !normalizedValue.isEmpty() && normalizedActual.endsWith(normalizedValue);
            case Contains:
                return !normalizedValue.isEmpty() && normalizedActual.contains(normalizedValue);
            case DashMatch:
                return normalizedActual.equals(normalizedValue) || normalizedActual.startsWith(normalizedValue + "-");
            case ContainsToken:
                return matchesToken(normalizedActual, normalizedValue, TokenCase.Sensitive);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }