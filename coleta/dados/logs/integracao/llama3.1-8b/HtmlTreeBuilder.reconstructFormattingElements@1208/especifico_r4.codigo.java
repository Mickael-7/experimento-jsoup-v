private void reconstructFormattingElements() {
    Element last = lastFormattingElement();
    if (last == null || onStack(last))
        return;

    if (formattingElements.size() > MaxUsedFormattingElements) {
        clearFormattingElementsToLastMarker();
        return;
    }

    Element entry = last;
    int pos = formattingElements.size() - 1;

    while (true) {
        if (entry == null || onStack(entry))
            break;
        entry = formattingElements.get(--pos);
    }

    while (true) {
        if (entry == null)
            break;
        entry = formattingElements.get(++pos);
        entry = Validate.expectNotNull(entry);

        Element newEl = recreateElement(entry);
        doInsertElement(newEl);

        formattingElements.set(pos, newEl);
        if (pos == formattingElements.size() - 1)
            break;
    }
}

private Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}