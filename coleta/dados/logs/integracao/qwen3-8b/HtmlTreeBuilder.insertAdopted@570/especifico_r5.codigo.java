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
    // ... (other class members and methods remain unchanged)

    void insertAdopted(Node node, Element target) {
        handleFosterInsertion(node, target);
        if (fosterInserts && isHtmlEl(target, InTableFoster)) {
            handleFosterInsertionInTableFoster(node, target);
        }
        insertAdopted(node, insertionTarget(target), null);
    }

    private void handleFosterInsertion(Node node, Element target) {
        if (fosterInserts && isHtmlEl(target, InTableFoster)) {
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
        }
    }

    private void handleFosterInsertionInTableFoster(Node node, Element target) {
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
    }

    static void insertAdopted(Node node, Element parent, @Nullable Node before) {
        // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
        // 4.15: If lastNode's parent is non-null, then remove lastNode.
        if (node.parent() != null) node.remove();
        // 4.16: Insert lastNode into target before refNode only if pre-insert validity holds.
        if (node.parent() != null || (before != null && before.parent() != parent)) return;
        if (parent instanceof Document && parent.childrenSize() != 0) return;
        for (Node ancestor = parent; ancestor != null; ancestor = ancestor.parent()) {
            if (ancestor == node) return;
        }
        if (before == null)
            parent.appendChild(node);
        else
            before.before(node);
    }
}