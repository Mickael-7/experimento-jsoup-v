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
        return handleOperator(actual, value, operator);
    }

    private static boolean handleOperator(String actual, String value, AttributeOperator operator) {
        switch (operator) {
            case Equals:
                return matchesEquals(actual, value);
            case NotEquals:
                return matchesNotEquals(actual, value);
            case StartsWith:
                return matchesStartsWith(actual, value);
            case EndsWith:
                return matchesEndsWith(actual, value);
            case Contains:
                return matchesContains(actual, value);
            case DashMatch:
                return matchesDashMatch(actual, value);
            case ContainsToken:
                return matchesContainsToken(actual, value);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }

    private static boolean matchesEquals(String actual, String value) {
        return actual.equals(value);
    }

    private static boolean matchesNotEquals(String actual, String value) {
        return !matchesEquals(actual, value);
    }

    private static boolean matchesStartsWith(String actual, String value) {
        return !value.isEmpty() && actual.startsWith(value);
    }

    private static boolean matchesEndsWith(String actual, String value) {
        return !value.isEmpty() && actual.endsWith(value);
    }

    private static boolean matchesContains(String actual, String value) {
        return !value.isEmpty() && actual.contains(value);
    }

    private static boolean matchesDashMatch(String actual, String value) {
        return actual.equals(value) || actual.startsWith(value + "-");
    }

    private static boolean matchesContainsToken(String actual, String value) {
        return matchesToken(actual, value, TokenCase.Sensitive);
    }
}