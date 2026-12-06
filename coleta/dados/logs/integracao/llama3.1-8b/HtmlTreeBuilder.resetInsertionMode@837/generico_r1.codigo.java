private void resetInsertionMode() {
    boolean originalStateChanged = false;

    // https://html.spec.whatwg.org/multipage/parsing.html#the-insertion-mode
    final HtmlTreeBuilderState origState = this.state;

    if (stack.size() == 0) { // nothing left of stack, just get to body
        transition(HtmlTreeBuilderState.InBody);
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
                    break LOOP;
                }
                break;
            case "tr":
                transition(HtmlTreeBuilderState.InRow);
                break LOOP;
            case "tbody":
            case "thead":
            case "tfoot":
                transition(HtmlTreeBuilderState.InTableBody);
                break LOOP;
            case "caption":
                transition(HtmlTreeBuilderState.InCaption);
                break LOOP;
            case "colgroup":
                transition(HtmlTreeBuilderState.InColumnGroup);
                break LOOP;
            case "table":
                transition(HtmlTreeBuilderState.InTable);
                break LOOP;
            case "template":
                HtmlTreeBuilderState tmplState = currentTemplateMode();
                Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                transition(tmplState);
                break LOOP;
            case "head":
                if (!last) {
                    transition(HtmlTreeBuilderState.InHead);
                    break LOOP;
                }
                break;
            case "body":
                transition(HtmlTreeBuilderState.InBody);
                break LOOP;
            case "frameset":
                transition(HtmlTreeBuilderState.InFrameset);
                break LOOP;
            case "html":
                transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                break LOOP;
        }
        if (last) {
            transition(HtmlTreeBuilderState.InBody);
            break;
        }
    }

    // Check if the state changed
    if (state != origState) {
        originalStateChanged = true;
    }

    // Reset active formatting elements
    clearFormattingElementsToLastMarker();

    // Reset pending table characters
    resetPendingTableCharacters();

    // Reset noscript state
    restoreNoscriptState();

    // Reset form element
    setFormElement(null);

    return originalStateChanged;
}

// Extracted method to clear formatting elements
private void clearFormattingElementsToLastMarker() {
    while (!formattingElements.isEmpty()) {
        Element el = removeLastFormattingElement();
        if (el == null)
            break;
    }
}

// Extracted method to reset pending table characters
private void resetPendingTableCharacters() {
    pendingTableCharacters.clear();
}

// Extracted method to restore noscript state
private void restoreNoscriptState() {
    noscriptState = null;
    setFormElement(noscriptState.savedFormElement);
}

// Extracted method to reset form element
private void setFormElement(@Nullable FormElement formElement) {
    this.formElement = formElement;
}