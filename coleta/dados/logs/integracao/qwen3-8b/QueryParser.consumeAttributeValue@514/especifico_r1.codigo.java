package org.jsoup.select;

import org.jsoup.helper.Regex;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.TokenQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QueryParser implements AutoCloseable {
    // ... (rest of the class remains unchanged except the refactored method)

    private Evaluator consumeAttributeValue(TokenQueue tq, boolean extendedValues) {
        return parseAttributeValue(tq, extendedValues);
    }

    private Evaluator parseAttributeValue(TokenQueue tq, boolean extendedValues) {
        return parseAttributeValueInternal(tq, extendedValues);
    }

    private Evaluator parseAttributeValueInternal(TokenQueue tq, boolean extendedValues) {
        consumeWhitespace(tq);
        boolean prefix = matchChomp(tq, '^');
        if (prefix && tq.isEmpty()) {
            return new Evaluator.AttributeStarting("");
        }
        String key = consumeAttributeName(tq, tq.matchChomp('*') ? "*" : consumeCssIdentifier(tq));
        consumeWhitespace(tq);
        if (tq.isEmpty()) {
            return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*")
                    ? new Evaluator.AttributeStarting("")
                    : new Evaluator.Attribute(key);
        }
        Validate.isFalse(prefix || key.equals("*"), "Attribute value comparison requires an attribute name");
        AttributeOperator operator = null;
        for (AttributeOperator candidate : AttributeOperators) {
            if (matchChomp(tq, candidate.symbol)) {
                operator = candidate;
                break;
            }
        }
        Validate.notNull(operator, "Attribute operator expected");
        AttributeValue operand = consumeAttributeValue(tq, extendedValues);
        String value = operand.value;
        CaseSensitivity flag = operand.flag;
        switch (operator) {
            case Equals: return new Evaluator.AttributeWithValue(key, value, flag);
            case NotEquals: return new Evaluator.AttributeWithValueNot(key, value, flag);
            case StartsWith: return new Evaluator.AttributeWithValueStarting(key, value, flag);
            case EndsWith: return new Evaluator.AttributeWithValueEnding(key, value, flag);
            case Contains: return new Evaluator.AttributeWithValueContaining(key, value, flag);
            case ContainsToken: return new Evaluator.AttributeWithValueContainingToken(key, value, flag);
            case DashMatch: return new Evaluator.AttributeWithValueDashPrefix(key, value, flag);
            default: throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }

    private void consumeWhitespace(TokenQueue tq) {
        tq.consumeWhitespace();
    }

    private boolean matchChomp(TokenQueue tq, char ch) {
        return tq.matchChomp(ch);
    }

    private String consumeCssIdentifier(TokenQueue tq) {
        return tq.consumeCssIdentifier();
    }

    private String consumeAttributeName(TokenQueue tq, String key) {
        if (matchChomp(tq, ':')) {
            String local = consumeCssIdentifier(tq);
            Validate.isFalse(key.equals("abs") && local.isEmpty(), "Absolute attribute key must have a name");
            Validate.notEmpty(local, "Attribute name expected");
            key += ":" + local;
        }
        return key;
    }

    private AttributeValue consumeAttributeValue(TokenQueue tq, boolean extendedValues) {
        consumeWhitespace(tq);
        boolean quoted = tq.matches('\'') || tq.matches('"');
        String value;
        CaseSensitivity flag = CaseSensitivity.Default;
        if (extendedValues && !quoted) {
            StringBuilder out = new StringBuilder();
            String whitespace = "";
            while (!tq.isEmpty()) {
                String part = tq.consumeCssValue(true);
                StringBuilder nextWhitespace = new StringBuilder();
                while (tq.matchesWhitespace()) nextWhitespace.append(tq.consume());
                CaseSensitivity nextFlag = attributeCase(part);
                if (tq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default) {
                    flag = nextFlag;
                } else {
                    out.append(whitespace).append(part);
                }
                whitespace = nextWhitespace.toString();
            }
            value = out.toString();
        } else {
            Validate.isFalse(tq.isEmpty(), "Attribute value expected");
            value = tq.consumeCssValue();
            boolean separated = tq.consumeWhitespace();
            if (!tq.isEmpty()) {
                Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
                String name = tq.consumeCssIdentifier();
                flag = attributeCase(name);
                Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
                tq.consumeWhitespace();
            }
        }
        Validate.isTrue(tq.isEmpty(), "Unexpected token after attribute value");
        return new AttributeValue(value, flag);
    }

    private static final class AttributeValue {
        final String value;
        final CaseSensitivity flag;

        AttributeValue(String value, CaseSensitivity flag) {
            this.value = value;
            this.flag = flag;
        }
    }

    private static CaseSensitivity attributeCase(String value) {
        String name = asciiLowerCase(value);
        return name.equals("i") ? CaseSensitivity.Insensitive :
               name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
    }
}