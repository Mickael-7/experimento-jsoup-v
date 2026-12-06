    void reconstructFormattingElements() {
        Element last = lastFormattingElement();
        if (last == null || onStack(last)) {
            return;
        }

        int size = formattingElements.size();
        int ceil = Math.max(0, size - MaxUsedFormattingElements);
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
                pos++;
                entry = formattingElements.get(pos);
            }
            entry = Validate.notNull(entry);

            Element newEl = recreateElement(entry);
            doInsertElement(newEl);

            formattingElements.set(pos, newEl);

            if (pos == size - 1) {
                break;
            }
        }
    }