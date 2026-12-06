    static final class Traversal {
        static final SoftPool<NodeIterator<Node>> NodeIterPool =
            new SoftPool<>(() -> new NodeIterator<>(new TextNode(""), Node.class)); // restart() replaces the placeholder root

        final Evaluator evaluator;

        final boolean startsAtSibling;
        final boolean descend;
        final boolean nextSiblingOnly;
        private final boolean wantsNodes;

        Traversal(ArrayList<Evaluator> alternatives, boolean startsAtSibling, boolean descend, boolean nextSiblingOnly) {
            evaluator = alternatives.size() == 1 ? alternatives.get(0) : new CombiningEvaluator.Or(alternatives);
            this.startsAtSibling = startsAtSibling;
            this.descend = descend;
            this.nextSiblingOnly = nextSiblingOnly;
            wantsNodes = evaluator.wantsNodes();
        }

        boolean matchesAny(Element context, Element subject) {
            Node start = first(subject);
            if (start == null) return false;
            @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
            try {
                return findMatch(context, subject, start, nodes);
            } finally {
                if (nodes != null) NodeIterPool.release(nodes);
                evaluator.reset();
            }
        }

        private boolean findMatch(Element context, Element subject, Node start, @Nullable NodeIterator<Node> nodes) {
            Node current = start;
            while (current != null) {
                if (nodes != null) {
                    nodes.restart(current);
                    if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
                }
                do {
                    Node candidate = nodes != null ? nodes.next() : current;
                    if (evaluator.matches(context, candidate, subject)) return true;
                } while (nodes != null && nodes.hasNext());
                current = next(current);
            }
            return false;
        }

        private @Nullable Node first(Element subject) {
            if (!startsAtSibling) {
                Node child = subject.firstChild();
                return descend && child != null ? subject : child;
            }
            return nextSiblingOnly || !descend && !wantsNodes ? subject.nextElementSibling() : subject.nextSibling();
        }

        private @Nullable Node next(Node start) {
            if (nextSiblingOnly || descend && !startsAtSibling) return null;
            return startsAtSibling && !descend && !wantsNodes ? start.nextElementSibling() : start.nextSibling();
        }
    }