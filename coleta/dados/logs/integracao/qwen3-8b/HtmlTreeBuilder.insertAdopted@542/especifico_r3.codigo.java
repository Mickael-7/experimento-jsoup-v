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
import org.jsoup.nodes.ProcessingInstruction;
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
     * Refactored method with improved structure using Extract Function, Decompose Conditional, and
     * Replace Nested Conditional with Guard Clauses.
     */
    void insertAdopted(Node node, Element target) {
        handleFosterInsertion(node, target);
    }

    private void handleFosterInsertion(Node node, Element target) {
        if (fosterInserts && isHtmlEl(target, InTableFoster)) {
            handleFosterParenting(node, target);
        } else {
            insertNode(node, target);
        }
    }

    private void handleFosterParenting(Node node, Element target) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element el = stack.get(pos);
            if (isHtmlEl(el, "template")) {
                insertAdopted(node, el, null);
                return;
            }
            if (isHtmlEl(el, "table")) {
                Element parent = el.parent();
                if (parent != null) {
                    insertAdopted(node, parent, el);
                } else {
                    insertAdopted(node, insertionTarget(stack.get(pos - 1)), null);
                }
                return;
            }
        }
        target = stack.get(0);
        insertAdopted(node, target, null);
    }

    private void insertNode(Node node, Element target) {
        insertionTarget(target).appendChild(node);
    }

    private Element insertionTarget(Element target) {
        return target == fragmentRoot && contextElement != null ? contextElement : target;
    }

    // ... (rest of the class remains unchanged)
}