package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.CDataNode;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.jsoup.parser.HtmlTreeBuilderState.Constants.Headings;
import static org.jsoup.parser.HtmlTreeBuilderState.ForeignContent;
import static org.jsoup.parser.Parser.*;

/**
 * HTML Tree Builder; creates a DOM from Tokens.
 */
public class HtmlTreeBuilder extends TreeBuilder {
    // ... (other fields and methods remain unchanged)

    /**
     * Refactored method to reduce cyclomatic complexity and cognitive complexity.
     */
    public void resetInsertionMode() {
        boolean stateChanged = false;
        HtmlTreeBuilderState originalState = this.state;
        HtmlTreeBuilderState newState = determineInsertionMode();
        if (newState != originalState) {
            this.state = newState;
            stateChanged = true;
        }
        if (stateChanged) {
            handleStateTransition();
        }
    }

    private HtmlTreeBuilderState determineInsertionMode() {
        if (stack.isEmpty()) {
            return HtmlTreeBuilderState.InBody;
        }

        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element node = stack.get(pos);
            String name = node.normalName();

            switch (name) {
                case "td":
                case "th":
                    return HtmlTreeBuilderState.InCell;
                case "tr":
                    return HtmlTreeBuilderState.InRow;
                case "tbody":
                case "thead":
                case "tfoot":
                    return HtmlTreeBuilderState.InTableBody;
                case "caption":
                    return HtmlTreeBuilderState.InCaption;
                case "colgroup":
                    return HtmlTreeBuilderState.InColumnGroup;
                case "table":
                    return HtmlTreeBuilderState.InTable;
                case "template":
                    return currentTemplateMode();
                case "head":
                    return HtmlTreeBuilderState.InHead;
                case "body":
                    return HtmlTreeBuilderState.InBody;
                case "frameset":
                    return HtmlTreeBuilderState.InFrameset;
                case "html":
                    return headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead;
            }
        }

        return HtmlTreeBuilderState.InBody;
    }

    private void handleStateTransition() {
        switch (state) {
            case InTable:
                if (onStack("thead") || onStack("tbody") || onStack("tfoot")) {
                    transition(HtmlTreeBuilderState.InTableBody);
                }
                break;
            case InTableBody:
                if (onStack("tbody") || onStack("tfoot") || onStack("thead")) {
                    transition(HtmlTreeBuilderState.InTableBody);
                } else if (onStack("table")) {
                    transition(HtmlTreeBuilderState.InTable);
                }
                break;
            case InCaption:
                if (onStack("table")) {
                    transition(HtmlTreeBuilderState.InTable);
                }
                break;
            case InColumnGroup:
                if (onStack("table")) {
                    transition(HtmlTreeBuilderState.InTable);
                }
                break;
            case InCell:
                if (onStack("tr")) {
                    transition(HtmlTreeBuilderState.InRow);
                }
                break;
            case InRow:
                if (onStack("table")) {
                    transition(HtmlTreeBuilderState.InTable);
                }
                break;
            case InHead:
                if (onStack("html")) {
                    transition(HtmlTreeBuilderState.AfterHead);
                }
                break;
            case AfterHead:
                if (onStack("html")) {
                    transition(HtmlTreeBuilderState.InBody);
                }
                break;
            case InBody:
                if (onStack("body")) {
                    transition(HtmlTreeBuilderState.InBody);
                }
                break;
            case InFrameset:
                if (onStack("html")) {
                    transition(HtmlTreeBuilderState.InFrameset);
                }
                break;
            case AfterBody:
                if (onStack("html")) {
                    transition(HtmlTreeBuilderState.AfterBody);
                }
                break;
            case AfterAfterBody:
                if (onStack("html")) {
                    transition(HtmlTreeBuilderState.AfterAfterBody);
                }
                break;
            case AfterAfterFrameset:
                if (onStack("html")) {
                    transition(HtmlTreeBuilderState.AfterAfterFrameset);
                }
                break;
        }
    }
}