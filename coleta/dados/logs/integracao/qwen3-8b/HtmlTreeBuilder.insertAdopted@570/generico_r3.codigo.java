void insertAdopted(Node node, Element target) {
    insertAdopted(node, target, null);
}

void insertAdopted(Node node, Element target, @Nullable Node before) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element el = stack.get(pos);
            if (isHtmlEl(el, "template")) {
                insertAdopted(node, el, null);
                return;
            }
            if (isHtmlEl(el, "table")) {
                Element parent = el.parent();
                if (parent != null) {
                    insertAdopted(node, parent, el);
                } else {
                    insertAdopted(node, insertionTarget(stack.get(pos - 1)), null);
                }
                return;
            }
        }
        target = stack.get(0);
    }
    insertAdopted(node, insertionTarget(target), before);
}

static void insertAdopted(Node node, Element parent, @Nullable Node before) {
    // 4.15: If lastNode's parent is non-null, then remove lastNode.
    if (node.parent() != null) node.remove();
    // 4.16: Insert lastNode into target before refNode only if pre-insert validity holds.
    if (node.parent() != null || (before != null && before.parent() != parent)) return;
    if (parent instanceof Document && parent.childrenSize() != 0) return;
    for (Node ancestor = parent; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) return;
    }
    if (before == null) {
        parent.appendChild(node);
    } else {
        before.before(node);
    }
}