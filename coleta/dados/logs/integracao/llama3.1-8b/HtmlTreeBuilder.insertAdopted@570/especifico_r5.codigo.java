private void insertAdopted(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        for (int pos = stack.size() -1; pos >= 0; pos--) {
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
    insertAdopted(node, insertionTarget(target), null);
}

// Extra method to make it more readable
private void insertAdopted(Node node, Element target, Element before) {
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

// Extra method to make it more readable
private void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertionTarget(target).appendChild(node);
}

// Extra method to make it more readable
private void insertInFosterParent(Node node) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (isHtmlEl(el, "template")) {
            el.appendChild(node); // template contents are stored on the element
            return;
        }
        if (isHtmlEl(el, "table")) {
            Element parent = el.parent();
            if (parent != null)
                el.before(node);
            else
                insertionTarget(stack.get(pos - 1)).appendChild(node);
            return;
        }
    }
    // https://html.spec.whatwg.org/multipage/parsing.html#appropriate-place-for-inserting-a-node
    // fragment case: insert into the first element on the stack (the html element)
    insertionTarget(stack.get(0)).appendChild(node);
}