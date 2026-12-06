package org.jsoup.select;

import org.jsoup.helper.Regex;
import org.jsoup.helper.Validate;
import org.jsoup.internal.CssMatching.AttributeOperator;
import org.jsoup.internal.CssMatching.CaseSensitivity;
import org.jsoup.internal.LegacyMatching;
import org.jsoup.parser.TokenQueue;
import org.jspecify.annotations.Nullable;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.StringUtil.trimAsciiWhitespace;

/**
 Parses attribute selectors in legacy query mode.
 Scheduled for removal with legacy mode in 1.26.1.
 */
final class LegacyQueryParser {
    private static final String[] AttributeOperators;
    static {
        AttributeOperator[] operators = AttributeOperator.values();
        AttributeOperators = new String[operators.length];
        for (int i = 0; i < operators.length; i++) AttributeOperators[i] = operators[i].symbol;
    }

    private LegacyQueryParser() {}

    /** Parses legacy attribute selectors, also accepting CSS case flags and {@code |=}. */
    static Evaluator attribute(TokenQueue tq, String query) {
        Evaluator css = tryCssAttribute(tq, query);
        if (css != null) return css;
        try (TokenQueue cq = new TokenQueue(tq.chompBalanced('[', ']'))) {
            return rawAttribute(cq, query);
        }
    }

    /** Tries CSS case flags or {@code |=}, leaving the query untouched if legacy parsing is needed. */
    private static @Nullable Evaluator tryCssAttribute(TokenQueue tq, String query) {
        String attribute;
        try {
            attribute = QueryParser.peekCssAttribute(query, tq.pos(), false);
        } catch (Selector.SelectorParseException e) {
            return null; // raw regexes may contain delimiters that aren't balanced CSS
        }
        try (TokenQueue probe = new TokenQueue(attribute)) {
            probe.consumeToAny(AttributeOperators);
            boolean dashPrefix = probe.matches("|=");
            if (probe.matches("~=") || !(dashPrefix || LegacyMatching.hasAttributeFlag(attribute))) return null;

            try (TokenQueue css = new TokenQueue(attribute)) {
                Evaluator eval = QueryParser.cssAttribute(css, false);
                if (dashPrefix || eval instanceof Evaluator.AttributeKeyPair &&
                    ((Evaluator.AttributeKeyPair) eval).flag != CaseSensitivity.Default) {
                    QueryParser.consumeAttribute(tq, attribute);
                    return eval;
                }
                // [attr= i] has no flag; preserve the leading space in its legacy value
            } catch (IllegalArgumentException e) {
                if (dashPrefix) throw e;
                // a trailing i or s may be part of an unquoted legacy value
            }
        }
        return null;
    }

    /** Parses legacy attribute names and values without decoding CSS escapes. */
    private static Evaluator rawAttribute(TokenQueue cq, String query) {
        Evaluator eval = parseAttributeOperator(cq);
        if (cq.isEmpty()) {
            if (eval instanceof Evaluator.Operator && ((Evaluator.Operator) eval).key.startsWith("^")) {
                Evaluator attributeStarting = extractKeyEvaluator(eval);
                attributeStarting = new Evaluator.AttributeStarting(((Evaluator.Attribute) attributeStarting).key);
                return attributeStarting;
            } else if (eval instanceof Evaluator.Operator && ((Evaluator.Operator) eval).key.equals("*")) {
                Evaluator attributeStarting = extractKeyEvaluator(eval);
                attributeStarting = new Evaluator.AttributeStarting("");
                return attributeStarting;
            } else {
                return eval;
            }
        } else {
            Evaluator attribute = extractOperatorEvaluator(eval);
            Evaluator value = extractValueEvaluator(parseAttributeValue(cq));
            return new Evaluator.AttributeWithOperator(attribute, value);
        }
    }

    private static boolean isAnyAttributeEvaluator(Evaluator eval) {
        return eval instanceof Evaluator.AttributeStarting && ((Evaluator.AttributeStarting) eval).key.isEmpty();
    }

    private static Evaluator extractKeyEvaluator(Evaluator eval) {
        if (eval instanceof Evaluator.Attribute) {
            return new Evaluator.Attribute(((Evaluator.Attribute) eval).key);
        } else if (eval instanceof Evaluator.AttributeStarting) {
            return new Evaluator.Attribute(((Evaluator.AttributeStarting) eval).key);
        } else {
            throw new UnsupportedOperationException("Unsupported evaluator type: " + eval.getClass());
        }
    }

    private static Evaluator extractValueEvaluator(Evaluator eval) {
        if (eval instanceof Evaluator.AttributeWithValue) {
            return new Evaluator.AttributeWithValue(((Evaluator.AttributeWithValue) eval).key, ((Evaluator.AttributeWithValue) eval).value);
        } else if (eval instanceof Evaluator.AttributeWithValueStarting) {
            return new Evaluator.AttributeWithValueStarting(((Evaluator.AttributeWithValueStarting) eval).key, ((Evaluator.AttributeWithValueStarting) eval).value);
        } else if (eval instanceof Evaluator.AttributeWithValueEnding) {
            return new Evaluator.AttributeWithValueEnding(((Evaluator.AttributeWithValueEnding) eval).key, ((Evaluator.AttributeWithValueEnding) eval).value);
        } else if (eval instanceof Evaluator.AttributeWithValueContaining) {
            return new Evaluator.AttributeWithValueContaining(((Evaluator.AttributeWithValueContaining) eval).key, ((Evaluator.AttributeWithValueContaining) eval).value);
        } else if (eval instanceof Evaluator.AttributeWithValueMatching) {
            return new Evaluator.AttributeWithValueMatching(((Evaluator.AttributeWithValueMatching) eval).key, ((Evaluator.AttributeWithValueMatching) eval).value);
        } else {
            throw new UnsupportedOperationException("Unsupported evaluator type: " + eval.getClass());
        }
    }

    private static Evaluator extractOperatorEvaluator(Evaluator eval) {
        if (eval instanceof Evaluator.Attribute) {
            return new Evaluator.Operator(((Evaluator.Attribute) eval).key);
        } else if (eval instanceof Evaluator.AttributeStarting) {
            return new Evaluator.Operator(((Evaluator.AttributeStarting) eval).key);
        } else {
            throw new UnsupportedOperationException("Unsupported evaluator type: " + eval.getClass());
        }
    }

    private static Evaluator parseAttributeOperator(TokenQueue cq) {
        String key = cq.consumeToAny(AttributeOperators);
        key = trimAsciiWhitespace(key);
        Validate.notEmpty(key);
        Validate.isFalse(asciiLowerCase(key).equals("abs:"), "Absolute attribute key must have a name");
        return new Evaluator.Operator(key);
    }

    private static Evaluator parseAttributeValue(TokenQueue cq) {
        if (cq.matchChomp('=')) {
            return new Evaluator.AttributeWithValue(cq.consume(), cq.remainder());
        } else if (cq.matchChomp("!=")) {
            return new Evaluator.AttributeWithValueNot(cq.consume(), cq.remainder());
        } else if (cq.matchChomp("^=")) {
            return new Evaluator.AttributeWithValueStarting(cq.consume(), cq.remainder());
        } else if (cq.matchChomp("$=")) {
            return new Evaluator.AttributeWithValueEnding(cq.consume(), cq.remainder());
        } else if (cq.matchChomp("*=")) {
            return new Evaluator.AttributeWithValueContaining(cq.consume(), cq.remainder());
        } else if (cq.matchChomp("~=")) {
            return new Evaluator.AttributeWithValueMatching(cq.consume(), Regex.compile(cq.remainder()));
        } else {
            throw new Selector.SelectorParseException(
                "Could not parse attribute query: unexpected token");
        }
    }
}
