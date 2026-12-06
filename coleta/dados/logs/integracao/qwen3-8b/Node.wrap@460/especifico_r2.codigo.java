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
        Node wrapNode = parseAndWrap(html);
        if (wrapNode == null) {
            return this;
        }

        Element wrap = (Element) wrapNode;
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
        return this;
    }

    private Node parseAndWrap(String html) {
        Element context = getContextElement();
        List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
        if (wrapChildren.isEmpty()) {
            return null;
        }
        Node wrapNode = wrapChildren.get(0);
        if (!(wrapNode instanceof Element)) {
            return null;
        }
        return wrapNode;
    }

    private Element getContextElement() {
        if (parentNode != null && parentNode instanceof Element) {
            return (Element) parentNode;
        }
        if (this instanceof Element) {
            return (Element) this;
        }
        return null;
    }

    private void addChildren(Node... children) {
        // ... (rest of the method remains unchanged)
    }

    private void replaceChild(Node out, Node in) {
        // ... (rest of the method remains unchanged)
    }

    private void removeChild(Node out) {
        // ... (rest of the method remains unchanged)
    }

    private void validateChild(Node child) {
        // ... (rest of the method remains unchanged)
    }

    private void validateChildren(Node[] children) {
        // ... (rest of the method remains unchanged)
    }

    private void reindexChildren(int index) {
        // ... (rest of the method remains unchanged)
    }

    private void setParentNodeUnchecked(Element parentNode) {
        // ... (rest of the method remains unchanged)
    }

    private void setParentNode(Node parentNode) {
        // ... (rest of the method remains unchanged)
    }

    private void setSiblingIndex(int siblingIndex) {
        // ... (rest of the method remains unchanged)
    }

    private int siblingIndex() {
        // ... (rest of the method remains unchanged)
    }

    private static Element getDeepChild(Element el) {
        // ... (rest of the method remains unchanged)
    }
}