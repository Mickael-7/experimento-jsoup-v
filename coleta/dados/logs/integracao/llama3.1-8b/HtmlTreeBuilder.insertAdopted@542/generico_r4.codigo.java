private void doInsertElement(Element el) {
    enforceStackDepthLimit();

    if (formElement != null && isHtmlEl(el, TagFormListed))
        formElement.addElement(el); // connect form controls to their form element

    // in HTML, the xmlns attribute if set must match what the parser set the tag's namespace to
    if (parser.getErrors().canAddError() && el.hasAttr("xmlns") && !el.attr("xmlns").equals(el.tag().namespace()))
        error("Invalid xmlns attribute [%s] on tag [%s]", el.attr("xmlns"), el.tagName());

    insertNode(el, currentElOrDoc());
    push(el);
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // If the target is the document, append the node to the root element
            target.appendChild(node);
        } else if (target.getOwnerDocument() == doc) {
            // If the target is not the document but its owner document is the same as the document we're parsing,
            // append the node to the target
            target.appendChild(node);
        } else {
            // Otherwise, insert the node at the beginning of the target
            target.insertBefore(node, target.firstChild);
        }
    }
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
                stack.get(pos - 1).appendChild(node);
            return;
        }
    }
    // https://html.spec.whatwg.org/multipage/parsing.html#appropriate-place-for-inserting-a-node
    // fragment case: insert into the first element on the stack (the html element)
    stack.get(0).appendChild(node);
}

/**
 * Inserts a node into the provided target element, without foster parenting.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target, boolean foster) {
    if (foster) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // If the target is the document, append the node to the root element
            target.appendChild(node);
        } else if (target.getOwnerDocument() == doc) {
            // If the target is not the document but its owner document is the same as the document we're parsing,
            // append the node to the target
            target.appendChild(node);
        } else {
            // Otherwise, insert the node at the beginning of the target
            target.insertBefore(node, target.firstChild);
        }
    }
}

/**
 * Inserts a node into the provided target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the provided target element, applying foster parenting when required.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target, boolean foster) {
    if (foster) {
        insertInFosterParent(node);
    } else {
        insertNode(node, target);
    }
}

/**
 * Inserts a node into the target element, applying foster parenting when required.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the provided target element, applying foster parenting when required.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target, boolean foster) {
    if (foster) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // If the target is the document, append the node to the root element
            target.appendChild(node);
        } else if (target.getOwnerDocument() == doc) {
            // If the target is not the document but its owner document is the same as the document we're parsing,
            // append the node to the target
            target.appendChild(node);
        } else {
            // Otherwise, insert the node at the beginning of the target
            target.insertBefore(node, target.firstChild);
        }
    }
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the provided target element, applying foster parenting when required.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target, boolean foster) {
    if (foster) {
        insertInFosterParent(node);
    } else {
        insertNode(node, target);
    }
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element, applying foster parenting when required.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target, boolean foster) {
    if (foster) {
        insertInFosterParent(node);
    } else {
        insertNode(node, target);
    }
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the provided target element, applying foster parenting when required.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target, boolean foster) {
    if (foster) {
        insertInFosterParent(node);
    } else {
        insertNode(node, target);
    }
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertNode(node, target, false);
}

/**
 * Inserts a node into the target element.
 * 
 * @param node the node to insert
 * @param target the target element where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insert