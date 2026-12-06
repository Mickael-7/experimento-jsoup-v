package org.jsoup.select;

import org.jsoup.helper.Regex;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.CDataNode;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.LeafNode;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.ProcessingInstruction;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.TokenQueue;
import org.jsoup.select.HasEvaluator.Traversal;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.StringUtil.trimAsciiWhitespace;
import static org.jsoup.select.StructuralEvaluator.ImmediateParentRun;

public class QueryParser implements AutoCloseable {
    // ... (rest of the class remains the same, only the method is refactored)

    public Evaluator cssAttribute(TokenQueue cq, boolean extendedValues) {
        parseAttributeHeader(cq, extendedValues);
        return handleAttributeOperatorAndValue(cq, extendedValues);
    }

    private void parseAttributeHeader(TokenQueue cq, boolean extendedValues) {
        cq.consumeWhitespace();
        boolean prefix = cq.matchChomp('^');
        if (prefix && cq.isEmpty()) {
            new Evaluator.AttributeStarting("");
        }
    }

    private Evaluator handleAttributeOperatorAndValue(TokenQueue cq, boolean extendedValues) {
        String key = consumeAttributeName(cq, cq.matchChomp('*') ? "*" : cq.consumeCssIdentifier());
        cq.consumeWhitespace();
        if (cq.isEmpty()) {
            return prefix ? new Evaluator.AttributeStarting(key) : key.equals("*") ? new Evaluator.AttributeStarting("") : new Evaluator.Attribute(key);
        }
        AttributeOperator operator = null;
        for (AttributeOperator candidate : AttributeOperators) {
            if (cq.matchChomp(candidate.symbol)) {
                operator = candidate;
                break;
            }
        }
        Validate.notNull(operator, "Attribute operator expected");
        AttributeValue operand = consumeAttributeValue(cq, extendedValues);
        String value = operand.value;
        CaseSensitivity flag = operand.flag;
        return handleAttributeOperatorSwitch(operator, key, value, flag);
    }

    private Evaluator handleAttributeOperatorSwitch(AttributeOperator operator, String key, String value, CaseSensitivity flag) {
        switch (operator) {
            case Equals:
                return new Evaluator.AttributeWithValue(key, value, flag);
            case NotEquals:
                return new Evaluator.AttributeWithValueNot(key, value, flag);
            case StartsWith:
                return new Evaluator.AttributeWithValueStarting(key, value, flag);
            case EndsWith:
                return new Evaluator.AttributeWithValueEnding(key, value, flag);
            case Contains:
                return new Evaluator.AttributeWithValueContaining(key, value, flag);
            case ContainsToken:
                return new Evaluator.AttributeWithValueContainingToken(key, value, flag);
            case DashMatch:
                return new Evaluator.AttributeWithValueDashPrefix(key, value, flag);
            default:
                throw new IllegalArgumentException("Unknown attribute operator: " + operator);
        }
    }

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
                if (cq.isEmpty() && out.length() != 0 && nextFlag != CaseSensitivity.Default) {
                    flag = nextFlag;
                } else {
                    out.append(whitespace).append(part);
                }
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