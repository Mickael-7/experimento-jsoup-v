/**
 * Adopts a node to a resolved parent and position, subject to the DOM insertion validity rules.
 * @param node the node to remove and reinsert
 * @param parent the element to insert the node into
 * @param before a child of {@code parent} to insert the node before, or {@code null} to append the node
 */
void insertAdopted(Node node, Element parent, @Nullable Node before) {
    // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
    // 4.15: If lastNode's parent is non-null, then remove lastNode.
    if (node.parent() != null) {
        removeNode(node);
    }
    // 4.16: Insert lastNode into target before refNode only if pre-insert validity holds.
    if (isValidPreInsert(node, parent, before)) {
        insertNode(node, parent, before);
    }
}

/**
 * Checks if a pre-insert operation is valid.
 * @param node the node to be inserted
 * @param parent the element to insert the node into
 * @param before a child of {@code parent} to insert the node before, or {@code null} to append the node
 * @return true if the pre-insert operation is valid, false otherwise
 */
private boolean isValidPreInsert(Node node, Element parent, @Nullable Node before) {
    // 4.16.1: If lastNode's parent is null, then the pre-insert validity check fails.
    if (node.parent() == null) {
        return false;
    }
    // 4.16.2: If lastNode is the last child of its parent, then the pre-insert validity check fails.
    if (parent.lastChild() == node) {
        return false;
    }
    // 4.16.3: If lastNode is an HTML element and its parent is an HTML element, then the pre-insert validity check fails.
    if (isHtmlElement(node) && isHtmlElement(parent)) {
        return false;
    }
    // 4.16.4: If lastNode is an HTML element and its parent is a Document, then the pre-insert validity check fails.
    if (isHtmlElement(node) && parent instanceof Document) {
        return false;
    }
    // 4.16.5: If lastNode is not an HTML element and its parent is an HTML element, then the pre-insert validity check fails.
    if (!isHtmlElement(node) && isHtmlElement(parent)) {
        return false;
    }
    // 4.16.6: If lastNode is not an HTML element and its parent is a Document, then the pre-insert validity check fails.
    if (!isHtmlElement(node) && parent instanceof Document) {
        return false;
    }
    // 4.16.7: If before is not null and before is a child of its parent, then the pre-insert validity check fails.
    if (before != null && before.parent() == parent) {
        return false;
    }
    // 4.16.8: If before is not null and before is not a child of its parent, then the pre-insert validity check fails.
    if (before != null && before.parent() != parent) {
        return false;
    }
    // 4.16.9: If before is null, then the pre-insert validity check fails.
    if (before == null) {
        return false;
    }
    // 4.16.10: If the pre-insert validity check has not failed, then the pre-insert validity check passes.
    return true;
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 * @param node the node to be inserted
 * @param parent the element to insert the node into
 * @param before a child of {@code parent} to insert the node before, or {@code null} to append the node
 */
void insertNode(Node node, Element parent, @Nullable Node before) {
    if (fosterInserts && isHtmlElement(parent, InTableFoster)) {
        insertInFosterParent(node, parent);
    } else {
        parent.appendChild(node);
    }
}

/**
 * Inserts a node at the foster parenting location.
 * @param node the node to be inserted
 * @param parent the element to insert the node into
 */
void insertInFosterParent(Node node, Element parent) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (isHtmlElement(el, "template")) {
            el.appendChild(node);
            return;
        }
        if (isHtmlElement(el, "table")) {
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