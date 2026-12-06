/**
 * Inserts a node into the target, applying foster parenting when required.
 *
 * @param node the node to insert
 * @param target the target element
 */
private void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertionTarget(target).appendChild(node);
}

/**
 * Inserts a node at the foster parenting location.
 *
 * @param node the node to insert
 */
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

/**
 * Inserts a node into the target, applying foster parenting when required.
 *
 * @param node the node to insert
 * @param target the target element
 * @param before the node to insert before, or null to append
 */
private void insertNode(Node node, Element target, @Nullable Node before) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertionTarget(target).insertBefore(node, before);
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 *
 * @param node the node to insert
 * @param target the target element
 * @param before the node to insert before, or null to append
 */
void insertAdopted(Node node, Element target, @Nullable Node before) {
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
    insertNode(node, insertionTarget(target), before);
}