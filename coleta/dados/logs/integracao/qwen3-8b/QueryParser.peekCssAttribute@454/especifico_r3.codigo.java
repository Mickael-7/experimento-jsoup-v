package org.jsoup.select;

import org.jsoup.helper.Regex;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.HasEvaluator.Traversal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.StringUtil.trimAsciiWhitespace;
import static org.jsoup.select.StructuralEvaluator.ImmediateParentRun;

public class QueryParser implements AutoCloseable {
    // ... rest of the class remains unchanged ...

    /**
     * Parses the attribute selector and returns the corresponding evaluator.
     */
    private static Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
        cq.consumeWhitespace();
        boolean prefix = cq.matchChomp('^');
        String key = consumeAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
        cq.consumeWhitespace();
        if (cq.isEmpty()) {
            return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*") ?
                new Evaluator.AttributeStarting("") : new Evaluator.Attribute(key);
        }
        AttributeOperator operator = null;
        for (AttributeOperator candidate : AttributeOperators) {
            if (cq.matchChomp(candidate.symbol)) { operator = candidate; break; }
        }
        Validate.notNull(operator, "Attribute operator expected");
        AttributeValue operand = consumeAttributeValue(cq, extendedValues);
        String value = operand.value;
        CaseSensitivity flag = operand.flag;
        return parseAttributeOperator(operator, key, value, flag);
    }

    private static Evaluator parseAttributeOperator(AttributeOperator operator, String key, String value, CaseSensitivity flag) {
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

    /**
     * Parses the contents of the attribute selector without advancing the query.
     */
    static String peekCssAttribute(String query, int offset, boolean extendedValues) {
        int start = offset + 1;
        char quote = 0;
        int depth = 1;
        for (int pos = start; pos < query.length(); pos++) {
            char c = query.charAt(pos);
            if (c == '\\') {
                pos++;
                continue;
            }
            if (quote != 0) {
                if (c == quote) quote = 0;
            } else if (c == '\'' || c == '"') {
                quote = c;
            } else if (extendedValues && c == '[') {
                depth++;
            } else if (c == ']' && --depth == 0) {
                return query.substring(start, pos);
            }
        }
        throw new Selector.SelectorParseException("Did not find balanced marker at '%s'", query.substring(start));
    }

    /**
     * Consumes the attribute value and returns the corresponding attribute value object.
     */
    private static AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
        cq.consumeWhitespace();
        boolean quoted = cq.matches('\'') || cq.matches('"');
        String value;
        CaseSensitivity flag = CaseSensitivity.Default;
        if (extendedValues && !quoted) {
            StringBuilder out = new StringBuilder();
            String whitespace = "";
            while (!cq.isEmpty()) {
                String part = cq.consumeCssValue(true);
                StringBuilder nextWhitespace = new StringBuilder();
                while (cq.matchesWhitespace()) nextWhitespace.append(cq.consume());
                CaseSensitivity nextFlag = attributeCase(part);
                if (cq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default)
                    flag = nextFlag;
                else
                    out.append(whitespace).append(part);
                whitespace = nextWhitespace.toString();
            }
            value = out.toString();
        } else {
            Validate.isFalse(cq.isEmpty(), "Attribute value expected");
            value = cq.consumeCssValue();
            boolean separated = cq.consumeWhitespace();
            if (!cq.isEmpty()) {
                Validate.isTrue(quoted || separated, "Attribute flag must follow a quoted value or whitespace");
                String name = cq.consumeCssIdentifier();
                flag = attributeCase(name);
                Validate.isTrue(flag != CaseSensitivity.Default, "Unknown attribute case flag: " + asciiLowerCase(name));
                cq.consumeWhitespace();
            }
        }
        Validate.isTrue(cq.isEmpty(), "Unexpected token after attribute value");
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

    /**
     * Consumes the attribute name and returns it.
     */
    private static String consumeAttributeName(TokenQueue cq, String key) {
        Validate.notEmpty(key, "Attribute name expected");
        if (cq.matchChomp(':')) {
            String local = cq.consumeCssIdentifier();
            Validate.isFalse(key.equals("abs") && local.isEmpty(), "Absolute attribute key must have a name");
            Validate.notEmpty(local, "Attribute name expected");
            key += ":" + local;
        }
        return key;
    }
}