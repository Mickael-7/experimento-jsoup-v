public class NodeTraversor {
    // cursor state
    private static final byte VisitHead = 0;
    private static final byte AfterHead = 1;
    private static final byte VisitTail = 2;

    private void traverse(NodeVisitor visitor, Node root, int depth, byte state) {
        Validate.notNull(visitor);
        Validate.notNull(root);
        Node node = root;
        final Node rootNext = root.nextSibling(); // don't traverse siblings beyond the original root

        while (true) {
            if (state == VisitHead) {
                // snapshot the current cursor position so we can recover if head() structurally changes it:
                Node parent = node.parentNode();
                Node next = node.nextSibling();
                int sibIndex = parent != null ? node.siblingIndex() : 0;

                visitor.head(node, depth);

                // any structural changes?
                if (parent != null && node.parentNode() != parent) { // removed / replaced / moved
                    Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
                    // ^^ the node now at this node's former position
                    Node boundary = depth == 0 ? rootNext : next;   // don't advance beyond this node when resuming
                    if (occupant != null && occupant != boundary) {
                        node = occupant;
                        state = AfterHead;                          // continue from that slot without re-heading it
                    } else if (depth == 0) {                        // root detached or replaced
                        break;
                    } else if (next != null && next.parentNode() == parent) {
                        node = next;                                // old slot is empty or shifted to the original next, visit
                    } else {                                        // removed last child; tail the parent next
                        node = parent;
                        depth--;
                        state = VisitTail;
                    }
                } else {
                    state = AfterHead;
                }
                continue;                                           // next loop handles the updated node/state
            }

            if (state == AfterHead && node.childNodeSize() > 0) { // descend into current children
                node = node.childNode(0);
                depth++;
                state = VisitHead;
                continue;
            }

            visitor.tail(node, depth);

            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == rootNext) break; // done with the original root range
                node = next;
                state = VisitHead;
            } else if (next != null) { // traverse siblings
                node = next;
                state = VisitHead;
            } else {                // no siblings left, ascend
                node = node.parentNode();
                depth--;
                state = VisitTail;
            }
        }
    }

    private FilterResult traverse(NodeFilter filter, Node root, int depth) {
        Validate.notNull(filter);
        Validate.notNull(root);
        Node node = root;

        while (node != null) {
            FilterResult result = filter.head(node, depth);
            if (result == FilterResult.STOP)
                return result;
            // Descend into child nodes:
            if (result == FilterResult.CONTINUE && node.childNodeSize() > 0) {
                node = node.childNode(0);
                ++depth;
                continue;
            }
            // No siblings, move upwards:
            while (true) {
                assert node != null; // depth > 0, so has parent
                if (!(node.nextSibling() == null && depth > 0)) break;
                // 'tail' current node:
                if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                    result = filter.tail(node, depth);
                    if (result == FilterResult.STOP)
                        return result;
                }
                Node prev = node; // In case we need to remove it below.
                node = node.parentNode();
                depth--;
                if (result == FilterResult.REMOVE)
                    prev.remove(); // Remove AFTER finding parent.
                result = FilterResult.CONTINUE; // Parent was not pruned.
            }
            // 'tail' current node, then proceed with siblings:
            if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                result = filter.tail(node, depth);
                if (result == FilterResult.STOP)
                    return result;
            }
            if (node == root)
                return result;
            Node prev = node; // In case we need to remove it below.
            node = node.nextSibling();
            if (result == FilterResult.REMOVE)
                prev.remove(); // Remove AFTER finding sibling.
        }
        // root == null?
        return FilterResult.CONTINUE;
    }

    public static void traverse(NodeVisitor visitor, Node root) {
        NodeTraversor traversor = new NodeTraversor();
        traversor.traverse(visitor, root, 0, VisitHead);
    }

    public static FilterResult filter(NodeFilter filter, Node root) {
        NodeTraversor traversor = new NodeTraversor();
        return traversor.traverse(filter, root, 0);
    }

    // Extrair Função
    private void headStructuralChanges(Node node, Node parent, int sibIndex) {
        Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
        Node boundary = 0 == parent.childNodeSize() ? null : parent.childNode(0);
        if (occupant != null && occupant != boundary) {
            node = occupant;
        } else if (0 == parent.childNodeSize()) {
            break;
        }
    }

    // Decompor Condicional
    private void traverseDescendants(Node node, int depth) {
        if (node.childNodeSize() > 0) {
            node = node.childNode(0);
            depth++;
        }
    }

    // Decompor Condicional
    private void traverseSiblings(Node node) {
        Node next = node.nextSibling();
        if (next != null) {
            node = next;
        } else {
            node = node.parentNode();
        }
    }

    // Decompor Condicional
    private void traverseRoot(Node root, Node rootNext) {
        if (rootNext == null) {
            break;
        }
        node = rootNext;
    }

    // Extrair Função
    private void traverseBeforeHead(Node node, byte state) {
        if (state == VisitHead) {
            // snapshot the current cursor position so we can recover if head() structurally changes it:
            Node parent = node.parentNode();
            Node next = node.nextSibling();
            int sibIndex = parent != null ? node.siblingIndex() : 0;

            visitor.head(node, depth);

            // any structural changes?
            if (parent != null && node.parentNode() != parent) { // removed / replaced / moved
                headStructuralChanges(node, parent, sibIndex);
            } else {
                state = AfterHead;
            }
        }
    }

    // Extrair Função
    private void traverseAfterHead(Node node, byte state) {
        if (state == AfterHead) {
            if (node.childNodeSize() > 0) {
                node = node.childNode(0);
                depth++;
                state = VisitHead;
            } else {
                visitor.tail(node, depth);
            }
        }
    }

    // Extrair Função
    private void traverseTail(Node node, byte state) {
        if (state == VisitTail) {
            visitor.tail(node, depth);
        }
    }

    // Extrair Função
    private void traverseBeforeTail(Node node, byte state) {
        if (state == VisitTail) {
            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == rootNext) break;
                node = next;
                state = VisitHead;
            } else if (next != null) {
                node = next;
                state = VisitHead;
            } else {
                node = node.parentNode();
                depth--;
                state = VisitTail;
            }
        }
    }

    // Extrair Função
    private void traverseAfterTail(Node node, byte state) {
        if (state == VisitHead) {
            Node next = node.nextSibling();
            if (depth == 0) {
                if (next == null || next == rootNext) break;
                node = next;
                state = VisitHead;
            } else if (next != null) {
                node = next;
                state = VisitHead;
            } else {
                node = node.parentNode();
                depth--;
                state = VisitTail;
            }
        }
    }

    // Substituir Condicional Aninhada por Cláusulas de Guarda
    private void traverse(NodeVisitor visitor, Node root, int depth, byte state, boolean beforeHead) {
        Validate.notNull(visitor);
        Validate.notNull(root);
        Node node = root;
        final Node rootNext = root.nextSibling(); // don't traverse siblings beyond the original root

        while (true) {
            if (beforeHead) {
                beforeHeadTraversal(visitor, node, depth, state);
            } else {
                afterHeadTraversal(visitor, node, depth, state);
            }

            if (state == VisitTail) {
                tailTraversal(visitor, node, depth);
            }

            if (state == VisitHead) {
                Node next = node.nextSibling();
                if (depth == 0) {
                    if (next == null || next == rootNext) break;
                    node = next;
                    state = VisitHead;
                } else if (next != null) {
                    node = next;
                    state = VisitHead;
                } else {
                    node = node.parentNode();
                    depth--;
                    state = VisitTail;
                }