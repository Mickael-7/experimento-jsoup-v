private void reconstructFormattingElements() {
    int pos = formattingElements.size() - 1;
    boolean skip = false;
    Element lastEntry = null;
    while (true) {
        if (pos == -1) {
            skip = true;
            break;
        }
        Element entry = formattingElements.get(pos--);
        if (entry == null)
            break;
        lastEntry = entry;
    }
    Element newEntry = null;
    while (true) {
        if (skip) {
            pos++;
            skip = false;
        }
        if (pos == formattingElements.size() - 1) {
            break;
        }
        Element entry = formattingElements.get(++pos);
        newEntry = entry;
        Element newEl = recreateElement(entry);
        doInsertElement(newEl);
        formattingElements.set(pos, newEl);
        if (pos == formattingElements.size() - 1) {
            break;
        }
    }
    if (newEntry != null) {
        newEl = recreateElement(newEntry);
        doInsertElement(newEl);
    }
}

private Element recreateElement(Element source) {
    Element element = new Element(source.tag(), null, source.attributes().clone());
    NodeInternals.clearEndSourceRange(element);
    return element;
}