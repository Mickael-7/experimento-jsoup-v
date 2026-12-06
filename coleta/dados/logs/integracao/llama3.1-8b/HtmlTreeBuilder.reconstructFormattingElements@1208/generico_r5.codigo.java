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
        Element newEl = recreateElement(entry);
        doInsertElement(newEl);
        formattingElements.set(pos, newEl);
        if (pos == size-1) // if not last entry in list, jump to 7
            break;
        pos++;
    }
}

private Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}