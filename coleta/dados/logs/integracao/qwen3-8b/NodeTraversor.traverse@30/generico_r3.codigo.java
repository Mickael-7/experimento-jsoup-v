public static void traverse(NodeVisitor visitor, Node root) {
    Validate.notNull(visitor);
    Validate.notNull(root);
    traverseInternal(visitor, root, 0);
}

private static void traverseInternal(NodeVisitor visitor, Node node, int depth) {
    Node parent = node.parentNode();
    Node next = node.nextSibling();
    int sibIndex = parent != null ? node.siblingIndex() : 0;
    
    visitor.head(node, depth);
    
    if (parent != null && node.parentNode() != parent) {
        Node occupant = sibIndex < parent.childNodeSize() ? parent.childNode(sibIndex) : null;
        Node boundary = depth == 0 ? node.nextSibling() : next;
        
        if (occupant != null && occupant != boundary) {
            traverseInternal(visitor, occupant, depth);
        } else if (depth == 0) {
            return;
        } else if (next != null && next.parentNode() == parent) {
            traverseInternal(visitor, next, depth);
        } else {
            traverseInternal(visitor, parent, depth - 1);
        }
    } else {
        if (node.childNodeSize() > 0) {
            traverseInternal(visitor, node.childNode(0), depth + 1);
        }
        visitor.tail(node, depth);
        
        Node nextNode = node.nextSibling();
        if (depth == 0) {
            if (nextNode == null || nextNode == node.nextSibling()) {
                return;
            }
            traverseInternal(visitor, nextNode, depth);
        } else if (nextNode != null) {
            traverseInternal(visitor, nextNode, depth);
        } else {
            traverseInternal(visitor, node.parentNode(), depth - 1);
        }
    }
}