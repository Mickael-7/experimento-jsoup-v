void insertAdopted(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertAdoptedRecursive(node, target);
    } else {
        insertAdoptedDirect(node, insertionTarget(target));
    }
}

private void insertAdoptedRecursive(Node node, Element target) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (isHtmlEl(el, "template")) {
            insertAdoptedDirect(node, el);
            return;
        }
        if (isHtmlEl(el, "table")) {
            Element parent = el.parent();
            if (parent != null) {
                insertAdoptedRecursive(node, parent);
            } else {
                insertAdoptedDirect(node, insertionTarget(stack.get(pos - 1)));
            }
            return;
        }
    }
    insertAdoptedDirect(node, insertionTarget(stack.get(0)));
}

private void insertAdoptedDirect(Node node, Element parent) {
    if (node.parent() != null) {
        node.remove();
    }
    if (parent instanceof Document && parent.childrenSize() != 0) {
        return;
    }
    for (Node ancestor = parent; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) {
            return;
        }
    }
    if (parent instanceof Element) {
        if (parent.hasAttribute("template")) {
            parent.appendChild(node);
        } else {
            parent.appendChild(node);
        }
    }
}