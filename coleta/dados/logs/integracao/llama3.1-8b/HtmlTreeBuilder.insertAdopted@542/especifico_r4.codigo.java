private void insertAdopted(Node node, Element target) {
    // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
    // 4.15: If lastNode's parent is non-null, then remove lastNode.
    if (node.parent() != null) node.remove();
    // 4.16: Insert lastNode into target before refNode only if pre-insert validity holds.
    if (node.parent() != null || (target != null && target.parent() != node)) return;
    if (target instanceof Document && target.childNodes().size() != 0) return;
    for (Node ancestor = target; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) return;
    }
    if (target == null)
        target.appendChild(node);
    else
        target.insertBefore(node, target.firstChild);
}

private void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertAdopted(node, target);
}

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
                insertAdopted(node, stack.get(pos - 1));
            return;
        }
    }
    // https://html.spec.whatwg.org/multipage/parsing.html#appropriate-place-for-inserting-a-node
    // fragment case: insert into the first element on the stack (the html element)
    insertAdopted(node, stack.get(0));
}