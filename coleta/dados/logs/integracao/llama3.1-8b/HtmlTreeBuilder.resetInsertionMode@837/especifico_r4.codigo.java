private void resetInsertionMode() {
    boolean changed = false;
    HtmlTreeBuilderState origState = this.state;
    if (stack.size() == 0) {
        transition(HtmlTreeBuilderState.InBody);
        changed = true;
    }

    LOOP: for (int pos = stack.size() - 1; pos >= 0; pos--) {
        boolean last = pos == 0;
        Element node = last && fragmentParsing ? contextElement : stack.get(pos);
        String name = node != null && isHtmlEl(node) ? node.normalName() : "";

        switch (name) {
            case "td":
            case "th":
                if (!last) {
                    transition(HtmlTreeBuilderState.InCell);
                    changed = true;
                    break LOOP;
                }
                break;
            case "tr":
                transition(HtmlTreeBuilderState.InRow);
                changed = true;
                break LOOP;
            case "tbody":
            case "thead":
            case "tfoot":
                transition(HtmlTreeBuilderState.InTableBody);
                changed = true;
                break LOOP;
            case "caption":
                transition(HtmlTreeBuilderState.InCaption);
                changed = true;
                break LOOP;
            case "colgroup":
                transition(HtmlTreeBuilderState.InColumnGroup);
                changed = true;
                break LOOP;
            case "table":
                transition(HtmlTreeBuilderState.InTable);
                changed = true;
                break LOOP;
            case "template":
                HtmlTreeBuilderState tmplState = currentTemplateMode();
                Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                transition(tmplState);
                changed = true;
                break LOOP;
            case "head":
                if (!last) {
                    transition(HtmlTreeBuilderState.InHead);
                    changed = true;
                    break LOOP;
                }
                break;
            case "body":
                transition(HtmlTreeBuilderState.InBody);
                changed = true;
                break LOOP;
            case "frameset":
                transition(HtmlTreeBuilderState.InFrameset);
                changed = true;
                break LOOP;
            case "html":
                transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                changed = true;
                break LOOP;
        }
        if (last) {
            transition(HtmlTreeBuilderState.InBody);
            changed = true;
            break;
        }
    }
    if (changed) {
        markInsertionMode();
        transition(state);
    }
}

private void generateImpliedEndTags(String excludeTag) {
    while (hasCurrentElement() && currentElement().tag().hasParserOption(HtmlTagOptions.ImpliedEnd)) {
        if (excludeTag != null && currentElementIs(excludeTag))
            break;
        pop();
    }
}

private void generateImpliedEndTags(boolean thorough) {
    final int option = thorough ? HtmlTagOptions.ThoroughImpliedEnd : HtmlTagOptions.ImpliedEnd;
    while (true) {
        if (!hasCurrentElement()) break;
        Tag tag = currentElement().tag();
        if (!tag.hasParserOption(option))
            break;
        pop();
    }
}

private void closeElement(String name) {
    generateImpliedEndTags(name);
    if (!currentElementIs(name)) error(state());
    popStackToClose(name);
}

private void generateImpliedEndTags() {
    generateImpliedEndTags(false);
}

private void reconstructFormattingElements() {
    Element last = lastFormattingElement();
    if (last == null || onStack(last))
        return;

    Element entry = last;
    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;
    int pos = size - 1;
    boolean skip = false;
    while (true) {
        if (pos == ceil) { // step 4. if none before, skip to 8
            skip = true;
            break;
        }
        entry = formattingElements.get(--pos); // step 5. one earlier than entry
        if (entry == null || onStack(entry)) // step 6 - neither marker nor on stack
            break; // jump to 8, else continue back to 4
    }
    while(true) {
        if (!skip) // step 7: on later than entry
            entry = formattingElements.get(++pos);
        entry = Validate.expectNotNull(entry); // should not occur, as we break at last element

        // 8. create new element from element, 9 insert into current node, onto stack
        skip = false; // can only skip increment from 4.
        Element newEl = recreateElement(entry);
        doInsertElement(newEl);

        // 10. replace entry with new entry
        formattingElements.set(pos, newEl);

        // 11
        if (pos == size-1) // if not last entry in list, jump to 7
            break;
    }
}

private void replaceFormattingElement(Element out, Element in, Element bookmark) {
    int pos = formattingElements.indexOf(bookmark);
    if (pos == -1) {
        error("Unable to restore formatting order for <%s>", out.tagName());
        removeFromActiveFormattingElements(out);
        addFormattingElement(formattingElements.size(), in);
    } else if (bookmark == out) {
        formattingElements.set(pos, in);
    } else {
        removeFromActiveFormattingElements(out);
        addFormattingElement(formattingElements.indexOf(bookmark) + 1, in);
    }
}

private void checkActiveFormattingElements(Element in){
    int numSeen = 0;
    final int size = formattingElements.size() -1;
    int ceil = size - MaxUsedFormattingElements; if (ceil <0) ceil = 0;

    for (int pos = size; pos >= ceil; pos--) {
        Element el = formattingElements.get(pos);
        if (el == null) // marker
            break;

        if (isSameFormattingElement(in, el))
            numSeen++;

        if (numSeen == 3) {
            formattingElements.remove(pos);
            break;
        }
    }
}

private void removeFromActiveFormattingElements(Element el) {
    for (int pos = formattingElements.size() -1; pos >= 0; pos--) {
        Element next = formattingElements.get(pos);
        if (next == el) {
            formattingElements.remove(pos);
            break;
        }
    }
}

private void pushActiveFormattingElements(Element in) {
    checkActiveFormattingElements(in);
    addFormattingElement(formattingElements.size(), in);
}

private void addFormattingElement(int pos, @Nullable Element element) {
    formattingElements.add(pos, element);
    if (formattingElements.size() > MaxFormattingElements)
        formattingElements.remove(0);
}

private void replaceActiveFormattingElement(Element out, Element in) {
    replaceInQueue(formattingElements, out, in);
}

private void insertMarkerToFormattingElements() {
    addFormattingElement(formattingElements.size(), null);
}

private void popStackToCloseAnyNamespace(String elName) {
    for (int pos = stack.size() -1; pos >= 0; pos--) {
        Element el = pop();
        if (el.nameIs(elName)) {
            return el;
        }
    }
    return null;
}

private void popStackToClose(String... elNames) {
    for (int pos = stack.size() -1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elNames)) {
            break;
        }
    }
}

private void clearStackToContext(String... nodeNames) {
    for (int pos = stack.size() -1; pos >= 0; pos--) {
        Element next = stack.get(pos);
        if (isHtmlEl(next) &&
            (StringUtil.in(next.normalName(), nodeNames) || next.nameIs("html")))
            break;
        else
            pop();
    }
}

private void clearStackToTableContext() {
    clearStackToContext("table", "template");
}

private void clearStackToTableBodyContext() {
    clearStackToContext("tbody", "tfoot", "thead", "template");
}

private void clearStackToTableRowContext() {
    clearStackToContext("tr", "template");
}

private void clearStackToTableScope() {
    clearStackToContext("tr", "tbody", "thead", "tfoot", "table", "template");
}

private void enterNoscript(Element boundary) {
    noscriptState = new NoscriptState(boundary, formElement);
    // Fallback form elements should not leak through the parser form pointer.
    setFormElement(null);
}

private void endNoscript() {
    NoscriptState state = Validate.expectNotNull(noscriptState, "Bug: noscript fallback closed with no island state");
    int boundary = noscriptBoundaryIndex(state);
    if (boundary == -1) {
        error(this.state);
        restoreNoscriptState();
        return;
    }
    if (stack.get(stack.size() - 1) != state.boundary)
        error(this.state);
    while (stack.size() > boundary)
        pop();
    restoreNoscriptState();
}

private void restoreNoscriptState() {
    NoscriptState state = Validate.expectNotNull(noscriptState, "Bug: no noscript island state to restore");
    noscriptState = null;
    setFormElement(state.savedFormElement);
}