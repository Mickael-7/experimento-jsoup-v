void insertAdopted(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertAdoptedWithFoster(node, target);
    } else {
        insertAdoptedWithoutFoster(node, target);
    }
}

private void insertAdoptedWithFoster(Node node, Element target) {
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
    insertAdopted(node, target, null);
}

private void insertAdoptedWithoutFoster(Node node, Element target) {
    insertAdopted(node, insertionTarget(target), null);
}

static void insertAdopted(Node node, Element parent, @Nullable Node before) {
    // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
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