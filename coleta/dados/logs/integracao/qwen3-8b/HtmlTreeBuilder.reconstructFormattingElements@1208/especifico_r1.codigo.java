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
    // ... (rest of the class remains unchanged except the refactored method)

    void reconstructFormattingElements() {
        checkFormattingElements();
        processFormattingElements();
    }

    private void checkFormattingElements() {
        Element last = lastFormattingElement();
        if (last == null || onStack(last)) {
            return;
        }
    }

    private void processFormattingElements() {
        Element entry = lastFormattingElement();
        int size = formattingElements.size();
        int ceil = size - MaxUsedFormattingElements;
        if (ceil < 0) {
            ceil = 0;
        }
        int pos = size - 1;
        boolean skip = false;

        while (true) {
            if (pos == ceil) {
                skip = true;
                break;
            }
            entry = formattingElements.get(--pos);
            if (entry == null || onStack(entry)) {
                break;
            }
        }

        while (true) {
            if (!skip) {
                entry = formattingElements.get(++pos);
            }
            entry = Validate.expectNotNull(entry);

            Element newEl = recreateElement(entry);
            doInsertElement(newEl);

            formattingElements.set(pos, newEl);

            if (pos == size - 1) {
                break;
            }
        }
    }

    private Element lastFormattingElement() {
        return formattingElements.size() > 0 ? formattingElements.get(formattingElements.size() - 1) : null;
    }

    private Element recreateElement(Element source) {
        Element element = new Element(source.tag(), null, source.attributes().clone());
        NodeInternals.clearEndSourceRange(element);
        return element;
    }

    static final int MaxFormattingElements = 512;
    static final int MaxUsedFormattingElements = 12;
}