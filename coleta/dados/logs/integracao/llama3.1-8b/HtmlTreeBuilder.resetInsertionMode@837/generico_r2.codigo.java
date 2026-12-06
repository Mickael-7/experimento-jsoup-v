private void resetInsertionMode() {
    Element currentElement = currentElement();
    if (currentElement == null) {
        transition(HtmlTreeBuilderState.InBody);
        return;
    }

    String name = currentElement.normalName();

    switch (name) {
        case "td":
        case "th":
            transition(HtmlTreeBuilderState.InCell);
            break;
        case "tr":
            transition(HtmlTreeBuilderState.InRow);
            break;
        case "tbody":
        case "thead":
        case "tfoot":
            transition(HtmlTreeBuilderState.InTableBody);
            break;
        case "caption":
            transition(HtmlTreeBuilderState.InCaption);
            break;
        case "colgroup":
            transition(HtmlTreeBuilderState.InColumnGroup);
            break;
        case "table":
            transition(HtmlTreeBuilderState.InTable);
            break;
        case "template":
            HtmlTreeBuilderState tmplState = currentTemplateMode();
            Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
            transition(tmplState);
            break;
        case "head":
            transition(HtmlTreeBuilderState.InHead);
            break;
        case "body":
            transition(HtmlTreeBuilderState.InBody);
            break;
        case "frameset":
            transition(HtmlTreeBuilderState.InFrameset);
            break;
        case "html":
            transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
            break;
        default:
            transition(HtmlTreeBuilderState.InBody);
    }
}

private void resetInsertionMode() {
    HtmlTreeBuilderState originalState = state;

    if (stack.isEmpty()) {
        transition(HtmlTreeBuilderState.InBody);
    } else {
        Element currentElement = stack.get(stack.size() - 1);
        String name = currentElement.normalName();

        switch (name) {
            case "td":
            case "th":
                transition(HtmlTreeBuilderState.InCell);
                break;
            case "tr":
                transition(HtmlTreeBuilderState.InRow);
                break;
            case "tbody":
            case "thead":
            case "tfoot":
                transition(HtmlTreeBuilderState.InTableBody);
                break;
            case "caption":
                transition(HtmlTreeBuilderState.InCaption);
                break;
            case "colgroup":
                transition(HtmlTreeBuilderState.InColumnGroup);
                break;
            case "table":
                transition(HtmlTreeBuilderState.InTable);
                break;
            case "template":
                HtmlTreeBuilderState tmplState = currentTemplateMode();
                Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                transition(tmplState);
                break;
            case "head":
                transition(HtmlTreeBuilderState.InHead);
                break;
            case "body":
                transition(HtmlTreeBuilderState.InBody);
                break;
            case "frameset":
                transition(HtmlTreeBuilderState.InFrameset);
                break;
            case "html":
                transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                break;
            default:
                transition(HtmlTreeBuilderState.InBody);
        }
    }

    if (originalState != state) {
        markInsertionMode();
    }
}