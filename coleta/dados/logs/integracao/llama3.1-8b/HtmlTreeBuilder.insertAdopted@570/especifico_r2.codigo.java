// Extrair Função
private boolean insertAdopted(Node node, Element target) {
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

// Decompor Condicional
private void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, target, before);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertAdopted(Node node, Element target) {
    insertAdopted(node, target, null);
}

// Extrair Função
void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertionTarget(target).appendChild(node);
}

// Decompor Condicional
void insertNode(Node node, Element target, boolean fosterInserts) {
    insertNode(node, target);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertNode(Node node, Element target, boolean foster) {
    insertNode(node, target);
}

// Extrair Função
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

// Decompor Condicional
private void insertInFosterParent(Node node, boolean isHtmlEl) {
    insertInFosterParent(node);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertInFosterParent(Node node) {
    insertInFosterParent(node);
}

// Extrair Função
private void insertAdopted(Node node, Element parent, @Nullable Node before) {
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

// Decompor Condicional
private void insertAdopted(Node node, Element parent, @Nullable Node before, boolean fosterInserts) {
    insertAdopted(node, parent, before);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertAdopted(Node node, Element parent, @Nullable Node before) {
    insertAdopted(node, parent, before);
}

// Extrair Função
private void insertAdopted(Node node, @Nullable Node before, Element target) {
    insertAdopted(node, target, before);
}

// Decompor Condicional
private void insertAdopted(Node node, @Nullable Node before, Element target, boolean fosterInserts) {
    insertAdopted(node, before, target);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertAdopted(Node node, @Nullable Node before, Element target) {
    insertAdopted(node, before, target);
}

// Extrair Função
private void insertAdopted(Node node, Element target, boolean fosterInserts) {
    insertAdopted(node, target);
}

// Decompor Condicional
private void insertAdopted(Node node, Element target, boolean fosterInserts, boolean foster) {
    insertAdopted(node, target, fosterInserts);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertAdopted(Node node, Element target) {
    insertAdopted(node, target, false);
}

// Extrair Função
private void insertAdopted(Node node, Element parent, @Nullable Node before, boolean fosterInserts) {
    insertAdopted(node, parent, before);
}

// Decompor Condicional
private void insertAdopted(Node node, Element parent, @Nullable Node before, boolean fosterInserts, boolean foster) {
    insertAdopted(node, parent, before, fosterInserts);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertAdopted(Node node, Element parent, @Nullable Node before) {
    insertAdopted(node, parent, before);
}

// Extrair Função
private void insertAdopted(Node node, Element target, boolean fosterInserts, boolean foster, boolean before) {
    insertAdopted(node, target, fosterInserts, foster);
}

// Decompor Condicional
private void insertAdopted(Node node, Element target, boolean fosterInserts, boolean foster, boolean before, boolean parent) {
    insertAdopted(node, target, fosterInserts, foster, before);
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
void insertAdopted(Node node, Element target) {
    insertAdopted(node, target, false, false, false);
}