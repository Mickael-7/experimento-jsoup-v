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
import static org.jsoup.internal.StringUtil.trimAsciiWhitespace;
import static org.jsoup.select.StructuralEvaluator.ImmediateParentRun;

public class QueryParser implements AutoCloseable {
    // ... (other code remains unchanged)

    private AttributeValue consumeAttributeValue(TokenQueue cq, boolean extendedValues) {
        return parseAttributeValue(cq, extendedValues);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues) {
        return parseAttributeValue(cq, extendedValues, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag) {
        return parseAttributeValue(cq, extendedValues, isFlag, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue) {
        return parseAttributeValue(cq, extendedValues, isFlag, isCaseFlag, isEnd, isEndOfValue, isEndOfFlag, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, isEndOfFlagValue, false);
    }

    private static AttributeValue parseAttributeValue(TokenQueue cq, boolean extendedValues, boolean isFlag, boolean isCaseFlag, boolean isEnd, boolean isEndOfValue, boolean isEndOfFlag, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOfFlagValue, boolean isEndOf