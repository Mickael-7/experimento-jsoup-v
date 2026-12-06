/**
 * Moves a node for adoption agency recovery to its adjusted insertion location.
 */
void insertAdopted(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertAdoptedInTable(node, target);
    } else {
        insertAdoptedInGeneral(node, target);
    }
}

/**
 * Moves a node for adoption agency recovery to its adjusted insertion location in a table foster parent.
 */
void insertAdoptedInTable(Node node, Element target) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (isHtmlEl(el, "template")) {
            insertAdopted(node, el, null); // template contents are stored on the element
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

/**
 * Moves a node to a resolved parent and position, subject to the DOM insertion validity rules.
 *
 * @param node the node to remove and reinsert
 * @param parent the element to insert the node into
 * @param before a child of {@code parent} to insert the node before, or {@code null} to append the node
 */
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
    if (before == null)
        parent.appendChild(node);
    else
        before.before(node);
}

/**
 * Inserts a node at the foster parenting location.
 */
void insertInFosterParent(Node node) {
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
 */
void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertionTarget(target).appendChild(node);
}