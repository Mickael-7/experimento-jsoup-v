/**
 * Run a depth-first controllable traversal of the root and all of its descendants.
 *
 * @param filter NodeFilter visitor.
 * @param root the root node point to traverse.
 * @return The filter result of the root node, or {@link FilterResult#STOP}.
 *
 * @see NodeFilter
 */
public static FilterResult filter(NodeFilter filter, Node root) {
    NodeNodeState state = NodeNodeState.from(root);
    return traverse(state, filter);
}

/**
 * Traverses the nodes in the given state and applies the filter.
 *
 * @param state The current state of the traversal.
 * @param filter The filter to apply.
 * @return The filter result of the root node, or {@link FilterResult#STOP}.
 */
private static FilterResult traverse(NodeNodeState state, NodeFilter filter) {
    while (state != null) {
        FilterResult result = filter.head(state.getNode(), state.getDepth());
        if (result == FilterResult.STOP)
            return result;

        // Descend into child nodes:
        if (result == FilterResult.CONTINUE && state.getNode().childNodeSize() > 0) {
            state = state.getChildNodeState();
            continue;
        }
        // No siblings, move upwards:
        while (true) {
            assert state != null; // depth > 0, so has parent
            if (!(state.getNextSibling() == null && state.getDepth() > 0)) break;
            // 'tail' current node:
            if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
                result = filter.tail(state.getNode(), state.getDepth());
                if (result == FilterResult.STOP)
                    return result;
            }
            Node prev = state.getNode(); // In case we need to remove it below.
            state = state.getParentNodeState();
            state.setDepth(state.getDepth() - 1);
            if (result == FilterResult.REMOVE)
                prev.remove(); // Remove AFTER finding parent.
            result = FilterResult.CONTINUE; // Parent was not pruned.
        }
        // 'tail' current node, then proceed with siblings:
        if (result == FilterResult.CONTINUE || result == FilterResult.SKIP_CHILDREN) {
            result = filter.tail(state.getNode(), state.getDepth());
            if (result == FilterResult.STOP)
                return result;
        }
        if (state.getNode() == state.getRoot())
            return result;
        Node prev = state.getNode(); // In case we need to remove it below.
        state = state.getNextSiblingState();
        if (result == FilterResult.REMOVE)
            prev.remove(); // Remove AFTER finding sibling.
    }
    // root == null?
    return FilterResult.CONTINUE;
}

private static class NodeNodeState {
    private final Node node;
    private final Node parent;
    private final int depth;
    private final Node nextSibling;

    private NodeNodeState(Node node, Node parent, int depth, Node nextSibling) {
        this.node = node;
        this.parent = parent;
        this.depth = depth;
        this.nextSibling = nextSibling;
    }

    public static NodeNodeState from(Node node) {
        Node parent = node.parentNode();
        Node nextSibling = node.nextSibling();
        return new NodeNodeState(node, parent, 0, nextSibling);
    }

    public Node getNode() {
        return node;
    }

    public Node getParent() {
        return parent;
    }

    public int getDepth() {
        return depth;
    }

    public Node getNextSibling() {
        return nextSibling;
    }

    public NodeNodeState getChildNodeState() {
        Node child = node.childNode(0);
        return new NodeNodeState(child, node, depth + 1, child.nextSibling());
    }

    public NodeNodeState getNextSiblingState() {
        Node nextSibling = this.nextSibling;
        if (nextSibling == null) {
            Node parent = this.parent;
            if (parent != null) {
                nextSibling = parent.nextSibling();
            }
        }
        return new NodeNodeState(nextSibling, parent, depth, null);
    }

    public NodeNodeState getParentNodeState() {
        return new NodeNodeState(node, null, depth - 1, null);
    }
}