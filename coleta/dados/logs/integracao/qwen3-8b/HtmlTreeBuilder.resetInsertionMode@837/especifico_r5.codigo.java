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
    // ... (rest of the class remains unchanged except the refactored method)

    boolean resetInsertionMode() {
        return determineInsertionMode();
    }

    private boolean determineInsertionMode() {
        final HtmlTreeBuilderState origState = this.state;

        if (stack.isEmpty()) {
            transition(HtmlTreeBuilderState.InBody);
        }

        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element node = (pos == 0 && fragmentParsing) ? contextElement : stack.get(pos);
            String name = node != null && isHtmlEl(node) ? node.normalName() : "";

            if (isInTableContext(name)) {
                transition(HtmlTreeBuilderState.InTable);
            } else if (isInTableBodyContext(name)) {
                transition(HtmlTreeBuilderState.InTableBody);
            } else if (isInTableRowContext(name)) {
                transition(HtmlTreeBuilderState.InRow);
            } else if (isInTableCellContext(name)) {
                transition(HtmlTreeBuilderState.InCell);
            } else if (isInHeadContext(name)) {
                transition(HtmlTreeBuilderState.InHead);
            } else if (isInBodyContext(name)) {
                transition(HtmlTreeBuilderState.InBody);
            } else if (isInFramesetContext(name)) {
                transition(HtmlTreeBuilderState.InFrameset);
            } else if (isInCaptionContext(name)) {
                transition(HtmlTreeBuilderState.InCaption);
            } else if (isInColumnGroupContext(name)) {
                transition(HtmlTreeBuilderState.InColumnGroup);
            } else if (isInTemplateContext(name)) {
                transition(currentTemplateMode());
            } else if (isInHeadAfterContext(name)) {
                transition(HtmlTreeBuilderState.AfterHead);
            } else if (isInBodyAfterContext(name)) {
                transition(HtmlTreeBuilderState.AfterBody);
            } else if (isInAfterAfterBodyContext(name)) {
                transition(HtmlTreeBuilderState.AfterAfterBody);
            } else if (isInAfterAfterFramesetContext(name)) {
                transition(HtmlTreeBuilderState.AfterAfterFrameset);
            } else if (isInAfterAfterFramesetContext(name)) {
                transition(HtmlTreeBuilderState.AfterAfterFrameset);
            } else {
                transition(HtmlTreeBuilderState.InBody);
            }

            if (state != origState) {
                return true;
            }
        }

        return state != origState;
    }

    private boolean isInTableContext(String name) {
        return name.equals("table");
    }

    private boolean isInTableBodyContext(String name) {
        return name.equals("tbody") || name.equals("thead") || name.equals("tfoot");
    }

    private boolean isInTableRowContext(String name) {
        return name.equals("tr");
    }

    private boolean isInTableCellContext(String name) {
        return name.equals("td") || name.equals("th");
    }

    private boolean isInHeadContext(String name) {
        return name.equals("head");
    }

    private boolean isInBodyContext(String name) {
        return name.equals("body");
    }

    private boolean isInFramesetContext(String name) {
        return name.equals("frameset");
    }

    private boolean isInCaptionContext(String name) {
        return name.equals("caption");
    }

    private boolean isInColumnGroupContext(String name) {
        return name.equals("colgroup");
    }

    private boolean isInTemplateContext(String name) {
        return name.equals("template");
    }

    private boolean isInHeadAfterContext(String name) {
        return name.equals("html") && headElement == null;
    }

    private boolean isInBodyAfterContext(String name) {
        return name.equals("html") && headElement != null;
    }

    private boolean isInAfterAfterBodyContext(String name) {
        return name.equals("body") && !isInBodyContext(name);
    }

    private boolean isInAfterAfterFramesetContext(String name) {
        return name.equals("frameset") && !isInFramesetContext(name);
    }
}