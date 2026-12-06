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
import org.jsoup.nodes.TextNode;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.jsoup.parser.HtmlTreeBuilderState.Constants.Headings;
import static org.jsoup.parser.HtmlTreeBuilderState.ForeignContent;
import static org.jsoup.parser.Parser.*;

public class HtmlTreeBuilder extends TreeBuilder {
    // ... rest of the class remains unchanged ...

    void insertAdopted(Node node, Element target) {
        handleFosterInsertion(node, target);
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

    static boolean isMathmlTextIntegration(Element el) {
        return (NamespaceMathml.equals(el.tag().namespace())
                && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
    }

    static boolean isHtmlEl(Element el) {
        return NamespaceHtml.equals(el.tag().namespace());
    }

    static boolean isHtmlEl(Element el, String normalName) {
        return isHtmlEl(el) && el.normalName().equals(normalName);
    }

    static boolean isHtmlEl(Element el, String[] normalNames) {
        return isHtmlEl(el) && inSorted(el.normalName(), normalNames);
    }

    static boolean isHtmlIntegration(Element el) {
        if (NamespaceMathml.equals(el.tag().namespace())
                && el.nameIs("annotation-xml")) {
            String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
            if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml"))
                return true;
        }
        return NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
    }

    void insertAdopted(Node node, Element parent, @Nullable Node before) {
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
}