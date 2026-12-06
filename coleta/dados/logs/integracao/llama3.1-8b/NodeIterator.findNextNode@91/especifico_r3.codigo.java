private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node == null) return null; // reached the end

        if (node.hasChildNodes()) {
            Node child = node.childNode(0);
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            node = child; // descend children
        } else if (node.nextSibling() != null) {
            node = node.nextSibling(); // in a descendant with no more children; traverse
        } else {
            Node parent = node.parent();
            if (parent == null || root.equals(parent)) {
                return null; // got back to root; complete
            }
            if (parent.nextSibling() != null) {
                node = parent.nextSibling(); // traverse
                break;
            } else {
                node = parent; // pop out of descendants
            }
        }
    }
}

private boolean hasChildren(Node node) {
    return node.hasChildNodes() || node.nextSibling() != null;
}

private boolean hasNextSibling(Node node) {
    return node.nextSibling() != null;
}

private boolean hasNextParent(Node node) {
    Node parent = node.parent();
    return parent != null && !root.equals(parent) && parent.nextSibling() != null;
}

private @Nullable Node findChild(Node node) {
    if (hasChildren(node)) {
        return type.isInstance(node.childNode(0)) ? type.cast(node.childNode(0)) : null;
    }
    return null;
}

private @Nullable Node findSibling(Node node) {
    if (hasNextSibling(node)) {
        return type.isInstance(node.nextSibling()) ? type.cast(node.nextSibling()) : null;
    }
    return null;
}

private @Nullable Node findParent(Node node) {
    Node parent = node.parent();
    if (parent == null || root.equals(parent)) return null;
    return hasNextParent(parent) ? findSibling(parent) : null;
}

private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node == null) return null; // reached the end

        if (type.isInstance(node)) return type.cast(node);

        if (hasChild(node)) {
            return findChild(node); // descend children
        } else if (hasNextSibling(node)) {
            return findSibling(node); // in a descendant with no more children; traverse
        } else {
            Node parent = node.parent();
            if (parent == null || root.equals(parent)) {
                return null; // got back to root; complete
            }
            return findParent(parent); // pop out of descendants
        }
    }
}

private boolean hasChild(Node node) {
    return node.hasChildNodes();
}

private boolean hasChild(Node node) {
    return node.hasChildNodes();
}

private boolean hasNextSibling(Node node) {
    return node.nextSibling() != null;
}

private boolean hasNextParent(Node node) {
    Node parent = node.parent();
    return parent != null && !root.equals(parent) && parent.nextSibling() != null;
}

private @Nullable Node findChild(Node node) {
    if (hasChildren(node)) {
        return type.isInstance(node.childNode(0)) ? type.cast(node.childNode(0)) : null;
    }
    return null;
}

private @Nullable Node findSibling(Node node) {
    if (hasNextSibling(node)) {
        return type.isInstance(node.nextSibling()) ? type.cast(node.nextSibling()) : null;
    }
    return null;
}

private @Nullable Node findParent(Node node) {
    Node parent = node.parent();
    if (parent == null || root.equals(parent)) return null;
    return hasNextParent(parent) ? findSibling(parent) : null;
}

private @Nullable T findNextNode() {
    Node node = current;
    while (true) {
        if (node == null) return null; // reached the end

        if (type.isInstance(node)) return type.cast(node);

        if (hasChild(node)) {
            return findChild(node); // descend children
        } else if (hasNextSibling(node)) {
            return findSibling(node); // in a descendant with no more children; traverse
        } else {
            Node parent = node.parent();
            if (parent == null || root.equals(parent)) {
                return null; // got back to root; complete
            }
            return findParent(parent); // pop out of descendants
        }
    }
}