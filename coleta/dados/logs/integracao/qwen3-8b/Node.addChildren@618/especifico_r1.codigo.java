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

    protected void addChildren(int index, Node... children) {
        validateChildren(children);
        addChildrenWithIndex(index, children);
    }

    private void addChildrenWithIndex(int index, Node[] children) {
        final List<Node> nodes = ensureChildNodes();
        assert this instanceof Element;
        Element parent = (Element) this;

        for (Node child : children) {
            child.setParentNodeUnchecked(parent);
        }
        nodes.addAll(index, Arrays.asList(children));
        // detaching incoming siblings may have invalidated the unchanged prefix
        if (parent.hasValidChildren()) {
            parent.reindexChildren(index);
        }
    }

    private void validateChildren(Node[] children) {
        Validate.notNull(children);
        for (Node child : children) {
            Validate.notNull(child, "Array must not contain any null objects");
            validateChild(child);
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
}