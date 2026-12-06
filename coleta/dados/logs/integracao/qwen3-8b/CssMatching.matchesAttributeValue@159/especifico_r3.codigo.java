package org.jsoup.internal;

import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.parser.HtmlTreeBuilder;
import org.jsoup.parser.Parser;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;

public final class CssMatching {
    // ... (rest of the class remains unchanged)

    public static boolean matchesAttributeValue(@Nullable String actual, String value, AttributeOperator operator,
                                                boolean ignoreCase) {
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
        return matchAttributeValueBasedOnOperator(actual, value, operator);
    }

    private static boolean matchAttributeValueBasedOnOperator(String actual, String value, AttributeOperator operator) {
        switch (operator) {
            case Equals:
                return matchEquals(actual, value);
            case StartsWith:
                return matchStartsWith(actual, value);
            case EndsWith:
                return matchEndsWith(actual, value);
            case Contains:
                return matchContains(actual, value);
            case DashMatch:
                return matchDashMatch(actual, value);
            case ContainsToken:
                return matchContainsToken(actual, value);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }

    private static boolean matchEquals(String actual, String value) {
        return actual.equals(value);
    }

    private static boolean matchStartsWith(String actual, String value) {
        return !value.isEmpty() && actual.startsWith(value);
    }

    private static boolean matchEndsWith(String actual, String value) {
        return !value.isEmpty() && actual.endsWith(value);
    }

    private static boolean matchContains(String actual, String value) {
        return !value.isEmpty() && actual.contains(value);
    }

    private static boolean matchDashMatch(String actual, String value) {
        return actual.equals(value) || actual.startsWith(value + "-");
    }

    private static boolean matchContainsToken(String actual, String value) {
        return matchesToken(actual, value, TokenCase.Sensitive);
    }
}