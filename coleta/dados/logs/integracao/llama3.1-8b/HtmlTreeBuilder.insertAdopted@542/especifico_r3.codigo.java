void insertAdopted(Node node, Element target) {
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

// ...

static void insertAdopted(Node node, Element parent, @Nullable Node before) {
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

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

void insertAdopted(Node node, Element parent, @Nullable Node before) {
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

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        if (target instanceof Document) {
            // In the case of a document, we can't insert at the beginning or end, so we must insert at the end.
            // If we insert at the end, we must make sure that the new node is a direct child of the document.
            insertAdopted(node, target);
        } else {
            insertionTarget(target).appendChild(node);
        }
    }
}

// ...

void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, insertionTarget(target), before);
}

// ...

// ...

void insertNode(Node node, Element target) {