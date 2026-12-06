package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.ProcessingInstruction;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.TextNode;
import org.jsoup.nodes.CDataNode;

import java.util.List;

public class HtmlTreeBuilder extends TreeBuilder {

    // ...

    private void doInsertElement(Element el) {
        enforceStackDepthLimit();

        // ...

        if (fosterInserts && isHtmlEl(target, InTableFoster)) {
            insertNodeInFosterParent(el);
        } else {
            insertNode(el, target);
        }
    }

    private void insertNodeInFosterParent(Element el) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element parent = stack.get(pos);
            if (isHtmlEl(parent, "template")) {
                parent.appendChild(el);
                return;
            }
            if (isHtmlEl(parent, "table")) {
                Element grandParent = parent.parent();
                if (grandParent != null)
                    grandParent.appendChild(el);
                else
                    insertNode(el, stack.get(pos - 1));
                return;
            }
        }
        // https://html.spec.whatwg.org/multipage/parsing.html#appropriate-place-for-inserting-a-node
        // fragment case: insert into the first element on the stack (the html element)
        stack.get(0).appendChild(el);
    }

    private void insertNode(Node node, Element target) {
        NodeInternals.sourceDataStart(node, 0);
        if (target instanceof Document) {
            ((Document) target).appendChild(node);
        } else {
            target.appendChild(node);
        }
    }

    private void insertNode(Node node, Element target, Element scope) {
        NodeInternals.sourceDataStart(node, 0);
        if (target instanceof Document) {
            ((Document) target).appendChild(node);
        } else {
            if (scope != null) {
                scope.appendChild(node);
            } else {
                target.appendChild(node);
            }
        }
    }

    private void insertAdopted(Node node, Element parent, @Nullable Node before) {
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

    private void insertAdopted(Node node, Element target) {
        insertAdopted(node, target, null);
    }

    private void insertAdopted(Node node, Element target, Element scope) {
        insertAdopted(node, target, null);
    }

    /**
     Inserts a node into the target, applying foster parenting when required.
     @param node the node to insert
     @param target the element to insert the node into
     @param scope the scope element to insert the node into
     */
    void insertNode(Node node, Element target, Element scope) {
        if (fosterInserts && isHtmlEl(target, InTableFoster)) {
            insertNodeInFosterParent(node);
        } else {
            insertNode(node, target, scope);
        }
    }

    // ...
}

package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.Document;

public class HtmlTreeBuilder extends TreeBuilder {

    // ...

    public void insertAdopted(Node node, Element target) {
        insertAdopted(node, target, null);
    }

    public void insertAdopted(Node node, Element target, Element scope) {
        insertNode(node, target, scope);
    }

    public void insertAdopted(Node node, Element parent, @Nullable Node before) {
        insertAdopted(node, parent, before);
    }

    // ...
}

private static void insertAdopted(Node node, Element parent, @Nullable Node before) {
    NodeInternals.sourceDataStart(node, 0);
    if (parent instanceof Document) {
        ((Document) parent).appendChild(node);
    } else {
        if (before != null) {
            before.before(node);
        } else {
            parent.appendChild(node);
        }
    }
}

void insertNode(Node node, Element target) {
    insertNode(node, target, null);
}

void insertNode(Node node, Element target, Element scope) {
    NodeInternals.sourceDataStart(node, 0);
    if (target instanceof Document) {
        ((Document) target).appendChild(node);
    } else {
        if (scope != null) {
            scope.appendChild(node);
        } else {
            target.appendChild(node);
        }
    }
}

private void insertNode(Node node, Element target, Element scope) {
    NodeInternals.sourceDataStart(node, 0);
    if (target instanceof Document) {
        ((Document) target).appendChild(node);
    } else {
        if (scope != null) {
            scope.appendChild(node);
        } else {
            target.appendChild(node);
        }
    }
}