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
import static org.jsoup.select.StructuralEvaluator.ImmediateParentRun;

/**
 * Parses a CSS selector into an Evaluator tree.
 */
public class QueryParser implements AutoCloseable {
    // ... (rest of the class remains the same)

    /**
     * Refactored method with extracted functions and guarded clauses.
     */
    public String peekCssAttribute(String query, int offset, boolean extendedValues) {
        return findAttributeContent(query, offset, extendedValues);
    }

    private String findAttributeContent(String query, int offset, boolean extendedValues) {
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
                if (c == quote) {
                    quote = 0;
                }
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
}