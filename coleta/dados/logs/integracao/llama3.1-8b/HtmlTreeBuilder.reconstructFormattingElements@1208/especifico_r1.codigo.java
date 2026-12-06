private void reconstructFormattingElements() {
    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;
    Element last = lastFormattingElement();
    if (last == null || onStack(last))
        return;

    int pos = size - 1;
    while (true) {
        if (pos == ceil) { // step 4. if none before, skip to 8
            break;
        }
        Element entry = formattingElements.get(--pos); // step 5. one earlier than entry
        if (entry == null || onStack(entry)) // step 6 - neither marker nor on stack
            break; // jump to 8, else continue back to 4
    }
    while(true) {
        Element entry = formattingElements.get(++pos);
        entry = Validate.expectNotNull(entry); // should not occur, as we break at last element

        // 8. create new element from element, 9 insert into current node, onto stack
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
    if (source == null) {
        return null;
    }
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}

private void checkActiveFormattingElements(Element in) {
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

private static boolean isSameFormattingElement(Element a, Element b) {
    // same if: same namespace, tag, and attributes. Element.equals only checks tag, might in future check children
    return a.normalName().equals(b.normalName()) &&
            // a.namespace().equals(b.namespace()) &&
            a.attributes().equals(b.attributes());
    // todo: namespaces
}

private void addFormattingElement(int pos, @Nullable Element element) {
    if (element == null) {
        addNullScopeMarker(pos);
    } else {
        formattingElements.add(pos, element);
        if (formattingElements.size() > MaxFormattingElements)
            formattingElements.remove(0);
    }
}

private void addNullScopeMarker(int pos) {
    formattingElements.add(pos, null);
    if (formattingElements.size() > MaxFormattingElements)
        formattingElements.remove(0);
}

private boolean isOnStackNotFormattingElement(Element in) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        final String elName = stack.get(pos).normalName();
        if (!inSorted(elName, Constants.Headings))
            return true;
    }
    return false;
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

private boolean isInActiveFormattingElements(Element el) {
    return formattingElements.contains(el);
}

private @Nullable Element getActiveFormattingElement(String nodeName) {
    for (int pos = formattingElements.size() -1; pos >= 0; pos--) {
        Element next = formattingElements.get(pos);
        if (next == null) // scope marker
            break;
        else if (next.nameIs(nodeName))
            return next;
    }
    return null;
}

private void replaceActiveFormattingElement(Element out, Element in) {
    replaceInQueue(formattingElements, out, in);
}

private void insertMarkerToFormattingElements() {
    addFormattingElement(formattingElements.size(), null);
}

private void addNullScopeMarker(int pos) {
    formattingElements.add(pos, null);
    if (formattingElements.size() > MaxFormattingElements)
        formattingElements.remove(0);
}

private boolean isOnStackNotFormattingElement(Element in) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        final String elName = stack.get(pos).normalName();
        if (!inSorted(elName, Constants.Headings))
            return true;
    }
    return false;
}

private void replaceInQueue(ArrayList<@Nullable Element> queue, Element out, Element in) {
    int i = queue.lastIndexOf(out);
    Validate.isTrue(i != -1);
    queue.set(i, in);
}

private void reconstructFormattingElements() {
    // ...
    while(true) {
        Element entry = formattingElements.get(++pos);
        entry = Validate.expectNotNull(entry); // should not occur, as we break at last element

        // 8. create new element from element, 9 insert into current node, onto stack
        Element newEl = recreateElement(entry);
        doInsertElement(newEl);

        // 10. replace entry with new entry
        formattingElements.set(pos, newEl);

        // 11
        if (pos == size-1) // if not last entry in list, jump to 7
            break;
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

private void addFormattingElement(int pos, @Nullable Element element) {
    if (element == null) {
        addNullScopeMarker(pos);
    } else {
        formattingElements.add(pos, element);
        if (formattingElements.size() > MaxFormattingElements)
            formattingElements.remove(0);
    }
}

private Element recreateElement(Element source) {
    if (source == null) {
        return null;
    }
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}

private static boolean isSameFormattingElement(Element a, Element b) {
    // same if: same namespace, tag, and attributes. Element.equals only checks tag, might in future check children
    return a.normalName().equals(b.normalName()) &&
            // a.namespace().equals(b.namespace()) &&
            a.attributes().equals(b.attributes());
    // todo: namespaces
}