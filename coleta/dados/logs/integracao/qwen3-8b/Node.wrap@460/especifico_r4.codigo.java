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
    // ... (previous code remains unchanged)

    public Node wrap(String html) {
        Validate.notEmpty(html);
        Node wrapNode = parseAndWrap(html);
        if (wrapNode instanceof Element) {
            Element wrap = (Element) wrapNode;
            Element deepest = getDeepChild(wrap);
            if (parentNode != null) {
                parentNode.replaceChild(this, wrap);
            }
            deepest.addChildren(this);
            handleRemainder(wrap, wrapChildren);
        }
        return this;
    }

    private Node parseAndWrap(String html) {
        Element context = getContextElement();
        List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
        return wrapChildren.isEmpty() ? null : wrapChildren.get(0);
    }

    private Element getContextElement() {
        return parentNode != null && parentNode instanceof Element ? (Element) parentNode : this instanceof Element ? (Element) this : null;
    }

    private void handleRemainder(Element wrap, List<Node> wrapChildren) {
        if (!wrapChildren.isEmpty()) {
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

    private Element getDeepChild(Element el) {
        Element child = el.firstElementChild();
        while (child != null) {
            el = child;
            child = child.firstElementChild();
        }
        return el;
    }
}