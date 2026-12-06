void reconstructFormattingElements() {
    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;
    for (int pos = size - 1; pos >= ceil; pos--) {
        Element entry = formattingElements.get(pos);
        if (entry == null || onStack(entry)) {
            break;
        }
        Element newEl = recreateElement(entry);
        doInsertElement(newEl);
        formattingElements.set(pos, newEl);
    }
}

Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}