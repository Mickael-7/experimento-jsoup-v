    public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                                boolean ignoreCase) {
        switch (operator) {
            case Equals:
                return matchesAttributeValueInternal(actual, value, ignoreCase, true);
            case NotEquals:
                return !matchesAttributeValueInternal(actual, value, ignoreCase, true);
            case StartsWith:
                return matchesAttributeValueInternal(actual, value, ignoreCase, false, true);
            case EndsWith:
                return matchesAttributeValueInternal(actual, value, ignoreCase, false, false);
            case Contains:
                return matchesAttributeValueInternal(actual, value, ignoreCase, false, false, true);
            case DashMatch:
                return matchesAttributeValueInternal(actual, value, ignoreCase, false, false, false, true);
            case ContainsToken:
                return matchesAttributeValueInternal(actual, value, ignoreCase, false, false, false, false);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }

    private static boolean matchesAttributeValueInternal(@Nullable String actual, String value, boolean ignoreCase,
                                                         boolean equals, boolean startsWith, boolean endsWith, boolean contains, boolean dashMatch) {
        if (actual == null) return false;

        if (ignoreCase) {
            actual = asciiLowerCase(actual);
            value = asciiLowerCase(value);
        }

        if (equals) {
            return actual.equals(value);
        }

        if (startsWith) {
            return !value.isEmpty() && actual.startsWith(value);
        }

        if (endsWith) {
            return !value.isEmpty() && actual.endsWith(value);
        }

        if (contains) {
            return !value.isEmpty() && actual.contains(value);
        }

        if (dashMatch) {
            return actual.equals(value) || actual.startsWith(value + "-");
        }

        return false;
    }