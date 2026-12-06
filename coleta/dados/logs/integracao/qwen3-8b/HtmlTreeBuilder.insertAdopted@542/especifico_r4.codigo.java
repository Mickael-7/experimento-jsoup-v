package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.Normalizer;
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

public class HtmlTreeBuilder extends TreeBuilder {
    // ... (rest of the class remains unchanged)

    void insertAdopted(Node node, Element target) {
        handleFosterInsertion(node, target);
        if (target instanceof Element) {
            insertAdoptedInTarget(node, (Element) target);
        }
    }

    private void handleFosterInsertion(Node node, Element target) {
        if (fosterInserts && isHtmlEl(target, InTableFoster)) {
            insertAdoptedInFosterParent(node, target);
        }
    }

    private void insertAdoptedInFosterParent(Node node, Element target) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element el = stack.get(pos);
            if (isHtmlEl(el, "template")) {
                insertAdoptedInFosterParent(node, el);
                return;
            }
            if (isHtmlEl(el, "table")) {
                Element parent = el.parent();
                if (parent != null) {
                    insertAdoptedInFosterParent(node, parent);
                } else {
                    insertAdoptedInFosterParent(node, insertionTarget(stack.get(pos - 1)));
                }
                return;
            }
        }
        target = stack.get(0);
    }

    private void insertAdoptedInTarget(Node node, Element target) {
        insertAdoptedInTarget(node, insertionTarget(target), null);
    }

    static void insertAdoptedInTarget(Node node, Element parent, @Nullable Node before) {
        if (node.parent() != null) {
            node.remove();
        }
        if (node.parent() != null || (before != null && before.parent() != parent)) {
            return;
        }
        if (parent instanceof Document && parent.childrenSize() != 0) {
            return;
        }
        for (Node ancestor = parent; ancestor != null; ancestor = ancestor.parent()) {
            if (ancestor == node) {
                return;
            }
        }
        if (before == null) {
            parent.appendChild(node);
        } else {
            before.before(node);
        }
    }
}