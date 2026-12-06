    public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                                boolean ignoreCase) {
        switch (operator) {
            case Equals:
                return matchesAttributeValueEquals(actual, value, ignoreCase);
            case NotEquals:
                return !matchesAttributeValueEquals(actual, value, ignoreCase);
            case StartsWith:
                return matchesAttributeValueStartsWith(actual, value, ignoreCase);
            case EndsWith:
                return matchesAttributeValueEndsWith(actual, value, ignoreCase);
            case Contains:
                return matchesAttributeValueContains(actual, value, ignoreCase);
            case DashMatch:
                return matchesAttributeValueDashMatch(actual, value, ignoreCase);
            case ContainsToken:
                return matchesAttributeValueContainsToken(actual, value, ignoreCase);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }

    private static boolean matchesAttributeValueEquals(@Nullable String actual, String value, boolean ignoreCase) {
        if (actual == null) return false;
        if (ignoreCase) {
            return asciiLowerCase(actual).equals(asciiLowerCase(value));
        }
        return actual.equals(value);
    }

    private static boolean matchesAttributeValueStartsWith(@Nullable String actual, String value, boolean ignoreCase) {
        if (actual == null || value.isEmpty()) return false;
        if (ignoreCase) {
            return asciiLowerCase(actual).startsWith(asciiLowerCase(value));
        }
        return actual.startsWith(value);
    }

    private static boolean matchesAttributeValueEndsWith(@Nullable String actual, String value, boolean ignoreCase) {
        if (actual == null || value.isEmpty()) return false;
        if (ignoreCase) {
            return asciiLowerCase(actual).endsWith(asciiLowerCase(value));
        }
        return actual.endsWith(value);
    }

    private static boolean matchesAttributeValueContains(@Nullable String actual, String value, boolean ignoreCase) {
        if (actual == null || value.isEmpty()) return false;
        if (ignoreCase) {
            return asciiLowerCase(actual).contains(asciiLowerCase(value));
        }
        return actual.contains(value);
    }

    private static boolean matchesAttributeValueDashMatch(@Nullable String actual, String value, boolean ignoreCase) {
        if (actual == null) return false;
        if (ignoreCase) {
            String lowerActual = asciiLowerCase(actual);
            String lowerValue = asciiLowerCase(value);
            return lowerActual.equals(lowerValue) || lowerActual.startsWith(lowerValue + "-");
        }
        return actual.equals(value) || actual.startsWith(value + "-");
    }

    private static boolean matchesAttributeValueContainsToken(@Nullable String actual, String value, boolean ignoreCase) {
        if (actual == null || value.isEmpty()) return false;
        if (ignoreCase) {
            return matchesToken(asciiLowerCase(actual), asciiLowerCase(value), TokenCase.AsciiInsensitive);
        }
        return matchesToken(actual, value, TokenCase.Sensitive);
    }