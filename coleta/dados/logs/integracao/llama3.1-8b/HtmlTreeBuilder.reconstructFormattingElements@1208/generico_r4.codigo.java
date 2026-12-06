void reconstructFormattingElements() {
    int size = formattingElements.size();
    if (size == 0) return;

    int ceil = size - MaxUsedFormattingElements;
    if (ceil < 0) ceil = 0;

    Element last = formattingElements.get(size - 1);
    if (last == null || onStack(last)) return;

    for (int pos = size - 2; pos >= ceil; pos--) {
        Element entry = formattingElements.get(pos);
        if (entry == null || onStack(entry)) break;

        Element newEl = recreateElement(entry);
        doInsertElement(newEl);
        formattingElements.set(pos, newEl);
    }
}

Element recreateElement(Element source) {
    Element element = source.clone();
    NodeInternals.clearEndSourceRange(element);
    return element;
}