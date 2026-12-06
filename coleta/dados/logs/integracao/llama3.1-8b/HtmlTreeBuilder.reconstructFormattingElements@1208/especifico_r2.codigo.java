private void reconstructFormattingElements() {
    int size = formattingElements.size();
    for (int pos = size - 1; pos >= 0; pos--) {
        Element entry = formattingElements.get(pos);
        if (entry == null) {
            continue;
        }
        Element newEl = recreateElement(entry);
        doInsertElement(newEl);
        replaceInQueue(formattingElements, entry, newEl);
    }
}

private Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}