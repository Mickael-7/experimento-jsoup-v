package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.Normalizer;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.parser.HtmlTreeBuilderState;
import org.jsoup.parser.HtmlTreeBuilderState.Constants;
import org.jsoup.parser.Parser;
import org.jsoup.parser.Token;

import java.util.ArrayList;
import java.util.List;

public class HtmlTreeBuilder extends TreeBuilder {
    // ... (rest of the class remains unchanged except for the refactored method)

    void insertAdopted(Node node, Element target) {
        handleFosterInsertion(node, target);
        insertAdoptedInternal(node, target);
    }

    private void handleFosterInsertion(Node node, Element target) {
        if (fosterInserts && isHtmlEl(target, Constants.InTableFoster)) {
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

    private void insertAdoptedInternal(Node node, Element target) {
        insertAdoptedInternal(target, node);
    }

    private static void insertAdoptedInternal(Element target, Node node) {
        if (node.parent() != null) node.remove();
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

    // ... (rest of the class remains unchanged)
}