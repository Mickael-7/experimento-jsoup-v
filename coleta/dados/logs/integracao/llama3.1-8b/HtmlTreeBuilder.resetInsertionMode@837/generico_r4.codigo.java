private void resetInsertionMode() {
    int stackSize = stack.size();
    while (stackSize > 0) {
        Element element = stack.get(stackSize - 1);
        if (element == null) break;
        if (element.tag().hasParserOption(HtmlTagOptions.Special)) {
            popStackToClose(element.normalName());
            break;
        }
        stackSize--;
    }

    if (stackSize == 0) {
        transition(HtmlTreeBuilderState.InBody);
    } else {
        transition(HtmlTreeBuilderState.getFor(stack.get(stackSize - 1)));
    }
}

private HtmlTreeBuilderState getFor(Element element) {
    switch (element.normalName()) {
        case "td":
        case "th":
            return HtmlTreeBuilderState.InCell;
        case "tr":
            return HtmlTreeBuilderState.InRow;
        case "tbody":
        case "thead":
        case "tfoot":
            return HtmlTreeBuilderState.InTableBody;
        case "caption":
            return HtmlTreeBuilderState.InCaption;
        case "colgroup":
            return HtmlTreeBuilderState.InColumnGroup;
        case "table":
            return HtmlTreeBuilderState.InTable;
        case "template":
            return HtmlTreeBuilderState.InTemplate;
        case "head":
            return HtmlTreeBuilderState.InHead;
        case "body":
            return HtmlTreeBuilderState.InBody;
        case "frameset":
            return HtmlTreeBuilderState.InFrameset;
        case "html":
            return HtmlTreeBuilderState.BeforeHead;
        default:
            return HtmlTreeBuilderState.InBody;
    }
}

private void generateImpliedEndTags(String excludeTag) {
    while (hasCurrentElement()) {
        Element element = currentElement();
        if (element.tag().hasParserOption(HtmlTagOptions.ImpliedEnd)) {
            if (excludeTag != null && element.normalName().equals(excludeTag)) break;
            pop();
        } else break;
    }
}