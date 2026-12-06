private boolean findMatch(Element context, Element subject, Node start, NodeIterator<Node> nodes) {
    return findMatchHelper(context, subject, start, nodes, false);
}

private boolean findMatchHelper(Element context, Element subject, Node start, NodeIterator<Node> nodes, boolean skipSubject) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (skipSubject && candidate == subject) continue;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private boolean findMatchHelper(Element context, Element subject, Node start, NodeIterator<Node> nodes, boolean skipSubject, boolean skipChild) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (skipSubject && candidate == subject) continue;
            if (skipChild && candidate == subject) continue;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

private boolean findMatchHelper(Element context, Element subject, Node start, NodeIterator<Node> nodes, boolean skipSubject, boolean skipChild, boolean skipNext) {
    for (; start != null; start = next(start)) {
        if (nodes != null) {
            nodes.restart(start);
            if (!startsAtSibling) nodes.next(); // search the whole tree, excluding the subject
        }
        do {
            Node candidate = nodes != null ? nodes.next() : start;
            if (skipSubject && candidate == subject) continue;
            if (skipChild && candidate == subject) continue;
            if (skipNext && candidate == start) continue;
            if (evaluator.matches(context, candidate, subject)) return true;
        } while (nodes != null && nodes.hasNext());
    }
    return false;
}

boolean matchesAny(Element context, Element subject) {
    Node start = first(subject);
    if (start == null) return false;
    @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
    try {
        return findMatchHelper(context, subject, start, nodes, false);
    } finally {
        if (nodes != null) NodeIterPool.release(nodes);
        // cached matches are only valid for this starting element
        evaluator.reset();
    }
}

boolean matchesAny(Element context, Element subject, boolean skipSubject) {
    Node start = first(subject);
    if (start == null) return false;
    @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
    try {
        return findMatchHelper(context, subject, start, nodes, skipSubject);
    } finally {
        if (nodes != null) NodeIterPool.release(nodes);
        // cached matches are only valid for this starting element
        evaluator.reset();
    }
}

boolean matchesAny(Element context, Element subject, boolean skipSubject, boolean skipChild) {
    Node start = first(subject);
    if (start == null) return false;
    @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
    try {
        return findMatchHelper(context, subject, start, nodes, skipSubject, skipChild);
    } finally {
        if (nodes != null) NodeIterPool.release(nodes);
        // cached matches are only valid for this starting element
        evaluator.reset();
    }
}

boolean matchesAny(Element context, Element subject, boolean skipSubject, boolean skipChild, boolean skipNext) {
    Node start = first(subject);
    if (start == null) return false;
    @Nullable NodeIterator<Node> nodes = descend ? NodeIterPool.borrow() : null;
    try {
        return findMatchHelper(context, subject, start, nodes, skipSubject, skipChild, skipNext);
    } finally {
        if (nodes != null) NodeIterPool.release(nodes);
        // cached matches are only valid for this starting element
        evaluator.reset();
    }
}