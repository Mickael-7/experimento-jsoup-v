private void insertAdopted(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element el = stack.get(pos);
            if (isHtmlEl(el, "template")) {
                insertAdopted(node, el, null); // template contents are stored on the element
                return;
            }
            if (isHtmlEl(el, "table")) {
                Element parent = el.parent();
                if (parent != null)
                    insertAdopted(node, parent, el);
                else
                    insertAdopted(node, insertionTarget(stack.get(pos - 1)), null);
                return;
            }
        }
        target = stack.get(0);
    }
    insertAdoptedHelper(node, target);
}

private void insertAdoptedHelper(Node node, Element target) {
    if (node.parent() != null) node.remove();
    if (node.parent() != null || (before != null && before.parent() != target)) return;
    if (target instanceof Document && target.childrenSize() != 0) return;
    for (Node ancestor = target; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) return;
    }
    if (before == null)
        target.appendChild(node);
    else
        before.before(node);
}

// Extrair Função
private void insertAdopted(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element el = stack.get(pos);
            if (isHtmlEl(el, "template")) {
                insertAdoptedHelper(node, el);
                return;
            }
            if (isHtmlEl(el, "table")) {
                Element parent = el.parent();
                if (parent != null)
                    insertAdoptedHelper(node, parent);
                else
                    insertAdoptedHelper(node, insertionTarget(stack.get(pos - 1)));
                return;
            }
        }
        target = stack.get(0);
    }
    insertAdoptedHelper(node, target);
}

private void insertAdoptedHelper(Node node, Element target) {
    insertAdoptedHelper(node, insertionTarget(target), null);
}

// Decompor Condicional
private void insertAdoptedHelper(Node node, Element target, @Nullable Node before) {
    // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
    // 4.15: If lastNode's parent is non-null, then remove lastNode.
    if (node.parent() != null) node.remove();
    // 4.16: Insert lastNode into target before refNode only if pre-insert validity holds.
    if (node.parent() != null || (before != null && before.parent() != target)) return;
    if (target instanceof Document && target.childrenSize() != 0) return;
    for (Node ancestor = target; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) return;
    }
    if (before == null)
        target.appendChild(node);
    else
        before.before(node);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private void insertAdoptedHelper(Node node, Element target, @Nullable Node before) {
    if (node.parent() != null) {
        node.remove();
        return;
    }
    if (node.parent() != null || (before != null && before.parent() != target)) {
        return;
    }
    if (target instanceof Document && target.childrenSize() != 0) {
        return;
    }
    for (Node ancestor = target; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) {
            return;
        }
    }
    if (before == null) {
        target.appendChild(node);
    } else {
        before.before(node);
    }
}