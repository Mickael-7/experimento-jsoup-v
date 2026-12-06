/**
 * Inserts a node into the target, applying foster parenting when required.
 *
 * @param node the node to insert
 * @param target the target element
 */
void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        insertionTarget(target).appendChild(node);
    }
}

/**
 * Inserts a node at the foster parenting location.
 *
 * @param node the node to insert
 */
void insertInFosterParent(Node node) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (isHtmlEl(el, "template")) {
            el.appendChild(node);
            return;
        }
        if (isHtmlEl(el, "table")) {
            Element parent = el.parent();
            if (parent != null) {
                el.before(node);
            } else {
                insertionTarget(stack.get(pos - 1)).appendChild(node);
            }
            return;
        }
    }
    // https://html.spec.whatwg.org/multipage/parsing.html#appropriate-place-for-inserting-a-node
    // fragment case: insert into the first element on the stack (the html element)
    insertionTarget(stack.get(0)).appendChild(node);
}

/**
 * Inserts a node into the target, without foster parenting.
 *
 * @param node the node to insert
 * @param target the target element
 */
void insertNodeWithoutFoster(Node node, Element target) {
    insertionTarget(target).appendChild(node);
}

void insertAdopted(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertAdopted(node, target, null);
    } else {
        insertAdopted(node, target, null);
    }
}

/**
 * Moves a node for adoption agency recovery to its adjusted insertion location.
 *
 * @param node the node to insert
 * @param target the target element
 * @param before the node to insert before, or null to append
 */
static void insertAdopted(Node node, Element target, @Nullable Node before) {
    // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
    // 4.15: If lastNode's parent is non-null, then remove lastNode.
    if (node.parent() != null) {
        node.remove();
    }
    // 4.16: Insert lastNode into target before refNode only if pre-insert validity holds.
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

/**
 * Inserts a node for adoption agency recovery to its adjusted insertion location.
 *
 * @param node the node to insert
 */
void insertAdopted(Node node) {
    insertAdopted(node, insertionTarget(node));
}