private void resetInsertionMode() {
    if (stack.isEmpty()) {
        transition(HtmlTreeBuilderState.InBody);
        return;
    }

    HtmlTreeBuilderState origState = this.state;
    boolean stateChanged = false;

    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element node = stack.get(pos);
        String name = node != null && isHtmlEl(node) ? node.normalName() : "";

        switch (name) {
            case "td":
            case "th":
                if (pos == 0) {
                    transition(HtmlTreeBuilderState.InCell);
                    stateChanged = true;
                    break;
                }
                break;
            case "tr":
                transition(HtmlTreeBuilderState.InRow);
                stateChanged = true;
                break;
            case "tbody":
            case "thead":
            case "tfoot":
                transition(HtmlTreeBuilderState.InTableBody);
                stateChanged = true;
                break;
            case "caption":
                transition(HtmlTreeBuilderState.InCaption);
                stateChanged = true;
                break;
            case "colgroup":
                transition(HtmlTreeBuilderState.InColumnGroup);
                stateChanged = true;
                break;
            case "table":
                transition(HtmlTreeBuilderState.InTable);
                stateChanged = true;
                break;
            case "template":
                HtmlTreeBuilderState tmplState = currentTemplateMode();
                Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                transition(tmplState);
                stateChanged = true;
                break;
            case "head":
                if (pos == 0) {
                    transition(HtmlTreeBuilderState.InHead);
                    stateChanged = true;
                    break;
                }
                break;
            case "body":
                transition(HtmlTreeBuilderState.InBody);
                stateChanged = true;
                break;
            case "frameset":
                transition(HtmlTreeBuilderState.InFrameset);
                stateChanged = true;
                break;
            case "html":
                transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                stateChanged = true;
                break;
        }
        if (stateChanged) {
            break;
        }
    }
    if (!stateChanged) {
        transition(HtmlTreeBuilderState.InBody);
    }
}

private void generateImpliedEndTags(String excludeTag) {
    while (hasCurrentElement() && currentElement().tag().hasParserOption(HtmlTagOptions.ImpliedEnd)) {
        if (excludeTag != null && currentElementIs(excludeTag))
            break;
        Element currentElement = currentElement();
        stack.remove(stack.lastIndexOf(currentElement));
        onNodeClosed(currentElement);
    }
}

private void generateImpliedEndTags() {
    generateImpliedEndTags(null);
}

/**
 * Pops HTML elements off the stack according to the implied end tag rules
 * @param thorough if we are thorough (includes table elements etc) or not
 */
private void generateImpliedEndTags(boolean thorough) {
    final int option = thorough ? HtmlTagOptions.ThoroughImpliedEnd : HtmlTagOptions.ImpliedEnd;
    while (true) {
        if (!hasCurrentElement()) break;
        Tag tag = currentElement().tag();
        if (!tag.hasParserOption(option))
            break;
        Element currentElement = currentElement();
        stack.remove(stack.lastIndexOf(currentElement));
        onNodeClosed(currentElement);
    }
}