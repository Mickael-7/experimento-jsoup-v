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
 * However, if the node is to be adopted, foster parenting will be applied in the insertAdopted method.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    insertAdopted(node, target);
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 * However, if the node is to be adopted, foster parenting will be applied in the insertAdopted method.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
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
    insertAdopted(node, insertionTarget(target), null);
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
 * Inserts a node into the target, applying foster parenting when required.
 * However, if the node is to be adopted, foster parenting will be applied in the insertAdopted method.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
void insertNode(Node node, Element target) {
    // if the node is to be adopted, use the insertAdopted method
    insertAdopted(node, target);
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        // apply foster parenting
        // ...
    } else {
        // do not apply foster parenting
        // ...
    }
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 * However, if the node is to be adopted, foster parenting will be applied in the insertAdopted method.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    if (isHtmlEl(target, InTableFoster)) {
        // apply foster parenting
        // ...
    } else {
        // do not apply foster parenting
        // ...
    }
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 * However, if the node is to be adopted, foster parenting will be applied in the insertAdopted method.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    if (fosterInserts) {
        // apply foster parenting
        // ...
    } else {
        // do not apply foster parenting
        // ...
    }
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 * However, if the node is to be adopted, foster parenting will be applied in the insertAdopted method.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    // apply foster parenting
    // ...
}

/**
 * Inserts a node into the target, applying foster parenting when required.
 * However, if the node is to be adopted, foster parenting will be applied in the insertAdopted method.
 *
 * @param node the node to insert
 * @param target the target where the node will be inserted
 */
private void insertNode(Node node, Element target) {
    // do not apply foster parenting
    // ...
}