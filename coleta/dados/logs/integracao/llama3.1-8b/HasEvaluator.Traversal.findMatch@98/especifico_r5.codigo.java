public class HasEvaluator extends Evaluator {
    // ...

    private boolean findMatch(Node start, NodeIterator<Node> nodes, Element context, Element subject) {
        for (; start != null; start = next(start)) {
            if (nodes != null) {
                nodes.restart(start);
                if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
            }
            do {
                Node candidate = nodes != null ? nodes.next() : start;
                if (evaluator.matches(context, candidate, subject)) return true;
            } while (nodes != null && nodes.hasNext());
        }
        return false;
    }

    private boolean findMatch(Element context, Element subject, Node start, NodeIterator<Node> nodes) {
        return findMatch(start, nodes, context, subject);
    }

    private boolean findMatchAny(Element context, Element subject, boolean startAtSibling, boolean descend, boolean nextSiblingOnly) {
        Node start = first(subject, startAtSibling, descend, nextSiblingOnly);
        if (start == null) return false;
        @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
        try {
            return findMatch(context, subject, start, nodes);
        } finally {
            if (nodes != null) NodeIterPool.release(nodes);
            // cached matches are only valid for this starting element
            evaluator.reset();
        }
    }

    private boolean findMatchAny(Element context, Element subject) {
        for (int i = 0; i < traversals.size(); i++) {
            if (traversals.get(i).matchesAny(context, subject)) return true;
        }
        return false;
    }

    private boolean matches(Element root, Element element) {
        if (web) {
            element = documentElementOrSelf(element); // use the document element when testing :has() on a Document
            if (element == null) return false;
        }
        if (!web) root = element;
        return findMatchAny(root, element);
    }

    private @Nullable Node first(Element subject, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly) {
        return first(subject, startsAtSibling, descend, nextSiblingOnly, evaluator.wantsNodes());
    }

    private @Nullable Node first(Element subject, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly, boolean wantsNodes) {
        if (!startsAtSibling) {
            Node child = subject.firstChild();
            return descend && child != null ? subject : child;
        }
        return nextSiblingOnly || !descend && !wantsNodes ? subject.nextElementSibling() : subject.nextSibling();
    }

    private @Nullable Node next(Node start, boolean nextSiblingOnly, boolean descend, boolean startsAtSibling) {
        if (nextSiblingOnly || descend && !startsAtSibling) return null;
        return startsAtSibling && !descend && !evaluator.wantsNodes() ? start.nextElementSibling() : start.nextSibling();
    }

    private @Nullable Node next(Node start) {
        return next(start, nextSiblingOnly, descend, startsAtSibling);
    }
}