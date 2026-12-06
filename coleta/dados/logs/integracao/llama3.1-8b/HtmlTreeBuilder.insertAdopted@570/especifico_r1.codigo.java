private boolean insertAdopted(Node node, Element target) {
    insertAdopted(node, insertionTarget(target), null);
}

private void insertAdopted(Node node, Element target, @Nullable Node before) {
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

private void insertAdopted(Node node, Element target) {
    insertAdopted(node, target, null);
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
                insertionTarget(stack.get(pos - 1)).appendChild(node);
            return;
        }
    }
    // https://html.spec.whatwg.org/multipage/parsing.html#appropriate-place-for-inserting-a-node
    // fragment case: insert into the first element on the stack (the html element)
    insertionTarget(stack.get(0)).appendChild(node);
}

private void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertionTarget(target).appendChild(node);
}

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

private void pushActiveFormattingElements(Element in) {
    checkActiveFormattingElements(in);
    addFormattingElement(formattingElements.size(), in);
}

private void addFormattingElement(int pos, @Nullable Element element) {
    formattingElements.add(pos, element);
    if (formattingElements.size() > MaxFormattingElements)
        formattingElements.remove(0);
}

private void replaceFormattingElement(Element out, Element in, Element bookmark) {
    int pos = formattingElements.indexOf(bookmark);
    if (pos == -1) {
        error("Unable to restore formatting order for <%s>", out.tagName());
        removeFromActiveFormattingElements(out);
        addFormattingElement(formattingElements.size(), in);
    } else if (bookmark == out) {
        formattingElements.set(pos, in);
    } else {
        removeFromActiveFormattingElements(out);
        addFormattingElement(formattingElements.indexOf(bookmark) + 1, in);
    }
}

private static boolean isSameFormattingElement(Element a, Element b) {
    // same if: same namespace, tag, and attributes. Element.equals only checks tag, might in future check children
    return a.normalName().equals(b.normalName()) &&
            // a.namespace().equals(b.namespace()) &&
            a.attributes().equals(b.attributes());
    // todo: namespaces
}

private void reconstructFormattingElements() {
    Element last = lastFormattingElement();
    if (last == null || onStack(last))
        return;

    Element entry = last;
    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;
    int pos = size - 1;
    boolean skip = false;
    while (true) {
        if (pos == ceil) { // step 4. if none before, skip to 8
            skip = true;
            break;
        }
        entry = formattingElements.get(--pos); // step 5. one earlier than entry
        if (entry == null || onStack(entry)) // step 6 - neither marker nor on stack
            break; // jump to 8, else continue back to 4
    }
    while(true) {
        if (!skip) // step 7: on later than entry
            entry = formattingElements.get(++pos);
        entry = Validate.expectNotNull(entry); // should not occur, as we break at last element

        // 8. create new element from element, 9 insert into current node, onto stack
        skip = false; // can only skip increment from 4.
        Element newEl = recreateElement(entry);
        doInsertElement(newEl);

        // 10. replace entry with new entry
        formattingElements.set(pos, newEl);

        // 11
        if (pos == size-1) // if not last entry in list, jump to 7
            break;
    }
}

private Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}

private void clearFormattingElementsToLastMarker() {
    while (!formattingElements.isEmpty()) {
        Element el = removeLastFormattingElement();
        if (el == null)
            break;
    }
}

private void removeFromActiveFormattingElements(Element el) {
    for (int pos = formattingElements.size() -1; pos >= 0; pos--) {
        Element next = formattingElements.get(pos);
        if (next == el) {
            formattingElements.remove(pos);
            break;
        }
    }
}

private void checkActiveFormattingElements(Element in){
    int numSeen = 0;
    final int size = formattingElements.size() -1;
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;

    for (int pos = size; pos >= ceil; pos--) {
        Element el = formattingElements.get(pos);
        if (el == null) // marker
            break;

        if (isSameFormattingElement(in, el))
            numSeen++;

        if (numSeen == 3) {
            formattingElements.remove(pos);
            break;
        }
    }
}

private void insertAdopted(Node node, Element target, @Nullable Node before) {
    insertAdopted(node, target);
}

private void insertAdopted(Node node, Element target) {
    insertAdopted(node, insertionTarget(target));
}

private void insertAdopted(Node node, Element target) {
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

private void insertAdopted(Node node) {
    insertAdopted(node, currentElOrDoc());
}

private void insertNode(Node node, Element target) {
    if (fosterInserts && isHtmlEl(target, InTableFoster))
        insertInFosterParent(node);
    else
        insertionTarget(target).appendChild(node);
}

private void insertNode(Node node) {
    insertNode(node, currentElOrDoc());
}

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

private void pushActiveFormattingElements(Element in) {
    checkActiveFormattingElements(in);
    addFormattingElement(formattingElements.size(), in);
}

private void addFormattingElement(int pos, @Nullable Element element) {
    formattingElements.add(pos, element);
    if (formattingElements.size() > MaxFormattingElements)
        formattingElements.remove(0);
}

private void replaceFormattingElement(Element out, Element in, Element bookmark) {
    int pos = formattingElements.indexOf(bookmark);
    if (pos == -1) {
        error("Unable to restore