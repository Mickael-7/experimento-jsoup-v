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
    // ... (rest of the class remains unchanged except for the refactored method)

    /**
     * Reset the insertion mode by searching up the stack for an appropriate insertion mode.
     */
    boolean resetInsertionMode() {
        return determineInsertionModeBasedOnStack();
    }

    private boolean determineInsertionModeBasedOnStack() {
        final HtmlTreeBuilderState origState = this.state;

        if (stack.isEmpty()) {
            transition(HtmlTreeBuilderState.InBody);
        }

        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            boolean last = pos == 0;
            Element node = last && fragmentParsing ? contextElement : stack.get(pos);
            String name = node != null && isHtmlEl(node) ? node.normalName() : "";

            if (name.equals("td") || name.equals("th")) {
                if (!last) {
                    transition(HtmlTreeBuilderState.InCell);
                    break;
                }
            } else if (name.equals("tr")) {
                transition(HtmlTreeBuilderState.InRow);
                break;
            } else if (name.equals("tbody") || name.equals("thead") || name.equals("tfoot")) {
                transition(HtmlTreeBuilderState.InTableBody);
                break;
            } else if (name.equals("caption")) {
                transition(HtmlTreeBuilderState.InCaption);
                break;
            } else if (name.equals("colgroup")) {
                transition(HtmlTreeBuilderState.InColumnGroup);
                break;
            } else if (name.equals("table")) {
                transition(HtmlTreeBuilderState.InTable);
                break;
            } else if (name.equals("template")) {
                transition(currentTemplateMode());
                break;
            } else if (name.equals("head")) {
                if (!last) {
                    transition(HtmlTreeBuilderState.InHead);
                    break;
                }
            } else if (name.equals("body")) {
                transition(HtmlTreeBuilderState.InBody);
                break;
            } else if (name.equals("frameset")) {
                transition(HtmlTreeBuilderState.InFrameset);
                break;
            } else if (name.equals("html")) {
                transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                break;
            }

            if (last) {
                transition(HtmlTreeBuilderState.InBody);
                break;
            }
        }

        return state != origState;
    }
}