    void reconstructFormattingElements() {
        Element last = lastFormattingElement();
        if (last == null || onStack(last)) {
            return;
        }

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
            Element entry = formattingElements.get(--pos);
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

    Element recreateElement(Element source) {
        Element element = new Element(source.tag(), null, source.attributes().clone());
        NodeInternals.clearEndSourceRange(element);
        return element;
    }

    static final int MaxFormattingElements = 512;
    static final int MaxUsedFormattingElements = 12;