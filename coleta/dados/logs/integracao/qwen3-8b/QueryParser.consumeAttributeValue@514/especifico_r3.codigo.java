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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.select.StructuralEvaluator.ImmediateParentRun;

public class QueryParser implements AutoCloseable {
    // ... (rest of the class remains unchanged, only the method is refactored)

    private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
        return parseAttributeValue(cq, extendedValues);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues) {
        return extractAttributeValue(cq, extendedValues);
    }

    private static void extractAttributeValue(TokenQueue cq, boolean extendedValues) {
        parseAttributeValueInternal(cq, extendedValues);
    }

    private static void parseAttributeValueInternal(TokenQueue cq, boolean extendedValues) {
        cq.consumeWhitespace();
        boolean quoted = cq.matches('\'') || cq.matches('"');
        String value;
        CaseSensitivity flag = CaseSensitivity.Default;
        if (extendedValues && !quoted) {
            parseExtendedAttributeValue(cq, flag);
        } else {
            parseQuotedAttributeValue(cq, value, flag);
        }
    }

    private static void parseExtendedAttributeValue(TokenQueue cq, CaseSensitivity flag) {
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
                whitespace = nextWhitespace.toString();
            }
        }
        value = out.toString();
    }

    private static void parseQuotedAttributeValue(TokenQueue cq, String value, CaseSensitivity flag) {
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

    private static CaseSensitivity attributeCase(String value) {
        String name = asciiLowerCase(value);
        return name.equals("i") ? CaseSensitivity.Insensitive :
            name.equals("s") ? CaseSensitivity.Sensitive : CaseSensitivity.Default;
    }
}