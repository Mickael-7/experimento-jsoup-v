private void reconstructFormattingElements() {
    Element last = lastFormattingElement();
    if (last == null || onStack(last))
        return;

    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;
    int pos = size - 1;

    while (true) {
        if (pos == ceil) 
            break;
        Element entry = formattingElements.get(--pos);
        if (entry == null || onStack(entry)) 
            break;
    }

    while (true) {
        if (pos == size-1)
            break;
        Element entry = formattingElements.get(++pos);
        entry = Validate.expectNotNull(entry);

        Element newEl = recreateElement(entry);
        doInsertElement(newEl);

        formattingElements.set(pos, newEl);

        if (pos == size-1)
            break;
    }

    while (true) {
        if (pos == ceil)
            break;
        Element entry = formattingElements.get(--pos);
        if (entry == null || onStack(entry))
            break;

        Element newEl = recreateElement(entry);
        doInsertElement(newEl);

        formattingElements.set(pos, newEl);
    }
}

private Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}