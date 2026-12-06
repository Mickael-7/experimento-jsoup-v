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
    // ... (other existing fields and methods remain unchanged)

    /**
     * Refactored method with reduced cyclomatic and cognitive complexity.
     */
    public void resetInsertionMode() {
        final HtmlTreeBuilderState origState = this.state;
        boolean modeChanged = false;

        if (stack.isEmpty()) {
            transition(HtmlTreeBuilderState.InBody);
            modeChanged = true;
        } else {
            modeChanged = resetInsertionModeInternal();
        }

        if (modeChanged && state != origState) {
            // Additional logic if needed
        }

        return modeChanged;
    }

    private boolean resetInsertionModeInternal() {
        boolean modeChanged = false;

        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element node = stack.get(pos);
            String name = node != null && isHtmlEl(node) ? node.normalName() : "";

            switch (name) {
                case "td":
                case "th":
                    if (pos == 0) {
                        transition(HtmlTreeBuilderState.InCell);
                        modeChanged = true;
                        break;
                    }
                    break;
                case "tr":
                    transition(HtmlTreeBuilderState.InRow);
                    modeChanged = true;
                    break;
                case "tbody":
                case "thead":
                case "tfoot":
                    transition(HtmlTreeBuilderState.InTableBody);
                    modeChanged = true;
                    break;
                case "caption":
                    transition(HtmlTreeBuilderState.InCaption);
                    modeChanged = true;
                    break;
                case "colgroup":
                    transition(HtmlTreeBuilderState.InColumnGroup);
                    modeChanged = true;
                    break;
                case "table":
                    transition(HtmlTreeBuilderState.InTable);
                    modeChanged = true;
                    break;
                case "template":
                    HtmlTreeBuilderState tmplState = currentTemplateMode();
                    Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                    transition(tmplState);
                    modeChanged = true;
                    break;
                case "head":
                    if (pos == 0) {
                        transition(HtmlTreeBuilderState.InHead);
                        modeChanged = true;
                        break;
                    }
                    break;
                case "body":
                    transition(HtmlTreeBuilderState.InBody);
                    modeChanged = true;
                    break;
                case "frameset":
                    transition(HtmlTreeBuilderState.InFrameset);
                    modeChanged = true;
                    break;
                case "html":
                    transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                    modeChanged = true;
                    break;
            }

            if (modeChanged && pos == 0) {
                break;
            }
        }

        if (!modeChanged && stack.size() > 0) {
            transition(HtmlTreeBuilderState.InBody);
            modeChanged = true;
        }

        return modeChanged;
    }
}