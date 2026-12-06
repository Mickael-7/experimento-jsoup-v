void reconstructFormattingElements() {
    // Check if the last formatting element is on the stack
    Element last = lastFormattingElement();
    if (last != null && onStack(last)) {
        // If it's on the stack, remove it and continue
        removeLastFormattingElement();
    }

    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;
    for (int pos = size - 1; pos >= ceil; pos--) {
        Element entry = formattingElements.get(pos);
        if (entry == null) {
            // If the entry is a marker, skip it
            continue;
        }

        // Create a new element from the entry
        Element newEl = recreateElement(entry);

        // Insert the new element into the current node and onto the stack
        doInsertElement(newEl);

        // Replace the entry with the new element
        formattingElements.set(pos, newEl);
    }
}

Element recreateElement(Element source) {
    // Create a new element with the same tag and attributes as the source
    Element element = new Element(source.tag(), null, source.attributes().clone());
    // Clear the end source range of the new element
    NodeInternals.clearEndSourceRange(element);
    return element;
}