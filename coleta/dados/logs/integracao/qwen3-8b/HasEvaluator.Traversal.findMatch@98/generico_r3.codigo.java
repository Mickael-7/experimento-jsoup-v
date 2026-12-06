    @Override
    public boolean matches(Element root, Element element) {
        if (web) {
            element = documentElementOrSelf(element); // use the document element when testing :has() on a Document
            if (element == null) return false;
        }
        if (!web) root = element;
        for (int i = 0; i < traversals.size(); i++) {
            if (traversals.get(i).matchesAny(root, element)) return true;
        }
        return false;
    }

    private static boolean findMatch(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes) {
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

    private static @Nullable Node first(Element subject) {
        if (!startsAtSibling) {
            Node child = subject.firstChild();
            return descend && child != null ? subject : child;
        }
        return nextSiblingOnly || !descend && !wantsNodes ? subject.nextElementSibling() : subject.nextSibling();
    }

    private static @Nullable Node next(Node start) {
        if (nextSiblingOnly || descend && !startsAtSibling) return null;
        return startsAtSibling && !descend && !wantsNodes ? start.nextElementSibling() : start.nextSibling();
    }