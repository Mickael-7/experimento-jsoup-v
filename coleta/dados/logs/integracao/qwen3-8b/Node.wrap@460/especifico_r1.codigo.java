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
    // ... (rest of the class remains the same)

    public Node wrap(String html) {
        Validate.notEmpty(html);
        boolean isElement = this instanceof Element;
        Element context = getContextElement();
        List<Node> wrapChildren = NodeUtils.parser(this).parseFragmentInput(html, context, baseUri());
        Node wrapNode = wrapChildren.get(0);
        if (!(wrapNode instanceof Element)) {
            return this;
        }

        Element wrap = (Element) wrapNode;
        Element deepest = getDeepChild(wrap);
        Node parent = parentNode;

        if (parent != null) {
            parent.replaceChild(this, wrap);
        }

        deepest.addChildren(this);

        if (wrapChildren.size() > 0) {
            for (int i = 0; i < wrapChildren.size(); i++) {
                Node remainder = wrapChildren.get(i);
                if (remainder == wrap) {
                    continue;
                }

                if (remainder.parentNode != null) {
                    remainder.parentNode.removeChild(remainder);
                }

                wrap.after(remainder);
            }
        }

        return this;
    }

    private Element getContextElement() {
        return parentNode != null && parentNode instanceof Element ? (Element) parentNode : this instanceof Element ? (Element) this : null;
    }

    private Element getDeepChild(Element el) {
        Element child = el.firstElementChild();
        while (child != null) {
            el = child;
            child = child.firstElementChild();
        }
        return el;
    }

    // ... (rest of the class remains the same)
}