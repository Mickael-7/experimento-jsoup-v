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

public class HtmlTreeBuilder extends TreeBuilder {
    // ... (rest of the class remains unchanged except for the refactored method)

    /**
     * Refactored method with reduced cyclomatic and cognitive complexity.
     */
    boolean resetInsertionMode() {
        return determineInsertionMode();
    }

    private boolean determineInsertionMode() {
        final HtmlTreeBuilderState origState = this.state;

        if (stack.isEmpty()) {
            transition(HtmlTreeBuilderState.InBody);
        } else {
            determineInsertionModeFromStack();
        }

        return state != origState;
    }

    private void determineInsertionModeFromStack() {
        boolean found = false;
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element node = stack.get(pos);
            String name = node.normalName();

            switch (name) {
                case "td":
                case "th":
                    if (pos == 0) {
                        transition(HtmlTreeBuilderState.InCell);
                        found = true;
                        break;
                    }
                    break;
                case "tr":
                    transition(HtmlTreeBuilderState.InRow);
                    found = true;
                    break;
                case "tbody":
                case "thead":
                case "tfoot":
                    transition(HtmlTreeBuilderState.InTableBody);
                    found = true;
                    break;
                case "caption":
                    transition(HtmlTreeBuilderState.InCaption);
                    found = true;
                    break;
                case "colgroup":
                    transition(HtmlTreeBuilderState.InColumnGroup);
                    found = true;
                    break;
                case "table":
                    transition(HtmlTreeBuilderState.InTable);
                    found = true;
                    break;
                case "template":
                    transition(currentTemplateMode());
                    found = true;
                    break;
                case "head":
                    if (pos == 0) {
                        transition(HtmlTreeBuilderState.InHead);
                        found = true;
                        break;
                    }
                    break;
                case "body":
                    transition(HtmlTreeBuilderState.InBody);
                    found = true;
                    break;
                case "frameset":
                    transition(HtmlTreeBuilderState.InFrameset);
                    found = true;
                    break;
                case "html":
                    transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                    found = true;
                    break;
            }

            if (found) {
                break;
            }
        }

        if (!found) {
            transition(HtmlTreeBuilderState.InBody);
        }
    }
}