@Override
void reconstructFormattingElements() {
    Element last = lastFormattingElement();
    if (last == null || onStack(last)) {
        return;
    }
    reconstructFormattingElementsInternal(last);
}

private void reconstructFormattingElementsInternal(Element last) {
    Element entry = last;
    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements;
    if (ceil < 0) {
        ceil = 0;
    }
    int pos = size - 1;
    boolean skip = false;

    while (true) {
        if (pos == ceil) {
            skip = true;
            break;
        }
        entry = formattingElements.get(--pos);
        if (entry == null || onStack(entry)) {
            break;
        }
    }

    while (true) {
        if (!skip) {
            entry = formattingElements.get(++pos);
        }
        entry = Validate.expectNotNull(entry);

        Element newEl = recreateElement(entry);
        doInsertElement(newEl);

        formattingElements.set(pos, newEl);

        if (pos == size - 1) {
            break;
        }
    }
}