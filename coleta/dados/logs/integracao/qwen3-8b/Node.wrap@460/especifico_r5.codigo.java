package org.jsoup.nodes;

import org.jsoup.helper.Validate;
import org.jsoup.internal.QuietAppendable;
import org.jsoup.internal.StringUtil;
import org.jsoup.parser.ParseSettings;
import org.jsoup.select.NodeFilter;
import org.jsoup.select.NodeVisitor;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public abstract class Node implements Cloneable {
    // ... (rest of the class remains unchanged)

    public Node wrap(String html) {
        Validate.notEmpty(html);
        if (parseAndWrap(html)) {
            handleWrapRemainder();
        }
        return this;
    }

    private boolean parseAndWrap(String html) {
        Element context = getContextElement();
        List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
        Node wrapNode = wrapChildren.get(0);
        if (!(wrapNode instanceof Element)) {
            return false;
        }
        return true;
    }

    private Element getContextElement() {
        return parentNode != null && parentNode instanceof Element ? (Element) parentNode : (this instanceof Element ? (Element) this : null);
    }

    private void handleWrapRemainder() {
        Element wrap = (Element) wrapChildren.get(0);
        Element deepest = getDeepChild(wrap);
        if (parentNode != null) {
            parentNode.replaceChild(this, wrap);
        }
        deepest.addChildren(this);
        if (wrapChildren.size() > 0) {
            for (int i = 0; i < wrapChildren.size(); i++) {
                Node remainder = wrapChildren.get(i);
                if (remainder != wrap) {
                    if (remainder.parentNode != null) {
                        remainder.parentNode.removeChild(remainder);
                    }
                    wrap.after(remainder);
                }
            }
        }
    }

    private void replaceChild(Node out, Node in) {
        Validate.isTrue(out.parentNode == this);
        Validate.notNull(in);
        if (out == in) {
            return;
        }
        Element parent = (Element) this;
        validateChild(in);
        in.setParentNodeUnchecked(parent);
        final int index = out.siblingIndex();
        ensureChildNodes().set(index, in);
        in.setSiblingIndex(index);
        out.parentNode = null;
        parent.childNodes.incrementMod();
    }

    private void removeChild(Node out) {
        Validate.isTrue(out.parentNode == this);
        Element el = (Element) this;
        if (el.hasValidChildren()) {
            ensureChildNodes().remove(out.siblingIndex);
        } else {
            ensureChildNodes().remove(out);
        }
        el.invalidateChildren();
        out.parentNode = null;
    }

    private void addChildren(Node... children) {
        validateChildren(children);
        final List<Node> nodes = ensureChildNodes();
        Element parent = (Element) this;
        for (Node child : children) {
            child.setParentNodeUnchecked(parent);
            nodes.add(child);
            child.setSiblingIndex(nodes.size() - 1);
        }
    }

    private void addChildren(int index, Node... children) {
        Validate.notNull(children);
        if (children.length == 0) {
            return;
        }
        validateChildren(children);
        final List<Node> nodes = ensureChildNodes();
        Element parent = (Element) this;
        final Node firstParent = children[0].parent();
        if (firstParent != null && firstParent.childNodeSize() == children.length) {
            boolean sameList = true;
            final List<Node> firstParentNodes = firstParent.ensureChildNodes();
            int i = children.length;
            while (i-- > 0) {
                if (children[i] != firstParentNodes.get(i)) {
                    sameList = false;
                    break;
                }
            }
            if (sameList) {
                firstParent.empty();
                nodes.addAll(index, Arrays.asList(children));
                for (int j = 0; j < children.length; j++) {
                    children[j].setParentNodeUnchecked(parent);
                }
                if (parent.hasValidChildren()) {
                    parent.reindexChildren(index);
                }
                return;
            }
        }
        for (Node child : children) {
            child.setParentNodeUnchecked(parent);
        }
        nodes.addAll(index, Arrays.asList(children));
        if (parent.hasValidChildren()) {
            parent.reindexChildren(index);
        }
    }

    private void validateChild(Node child) {
        Validate.isFalse(child == this, "Cannot add a node here because it would create a cycle.");
        if (child.childNodeSize() == 0) {
            return;
        }
        for (Node ancestor = parentNode; ancestor != null; ancestor = ancestor.parentNode) {
            Validate.isFalse(ancestor == child, "Cannot add a node here because it would create a cycle.");
        }
    }

    private void validateChildren(Node[] children) {
        Validate.notNull(children);
        for (Node child : children) {
            Validate.notNull(child, "Array must not contain any null objects");
            validateChild(child);
        }
    }
}