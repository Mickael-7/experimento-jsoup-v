private boolean resetInsertionMode() {
    // https://html.spec.whatwg.org/multipage/parsing.html#the-insertion-mode
    final HtmlTreeBuilderState origState = this.state;

    if (stack.size() == 0) { // nothing left of stack, just get to body
        transition(HtmlTreeBuilderState.InBody);
    }

    HtmlTreeBuilderState targetState = null;
    LOOP: for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element node = stack.get(pos);
        String name = node != null && isHtmlEl(node) ? node.normalName() : "";

        switch (name) {
            case "td":
            case "th":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InCell);
                    break LOOP;
                }
                break;
            case "tr":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InRow);
                    break LOOP;
                }
                break;
            case "tbody":
            case "thead":
            case "tfoot":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InTableBody);
                    break LOOP;
                }
                break;
            case "caption":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InCaption);
                    break LOOP;
                }
                break;
            case "colgroup":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InColumnGroup);
                    break LOOP;
                }
                break;
            case "table":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InTable);
                    break LOOP;
                }
                break;
            case "template":
                if (!isInScope(node)) {
                    HtmlTreeBuilderState tmplState = currentTemplateMode();
                    Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                    transition(tmplState);
                    break LOOP;
                }
                break;
            case "head":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InHead);
                    break LOOP;
                }
                break;
            case "body":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InBody);
                    break LOOP;
                }
                break;
            case "frameset":
                if (!isInScope(node)) {
                    transition(HtmlTreeBuilderState.InFrameset);
                    break LOOP;
                }
                break;
            case "html":
                if (!isInScope(node)) {
                    transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                    break LOOP;
                }
                break;
        }
        if (targetState != null) {
            break;
        }
    }
    if (targetState == null) {
        transition(HtmlTreeBuilderState.InBody);
    }
    return state != origState;
}

private boolean isInScope(Element element) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (el == element) {
            return true;
        }
        if (el.tag().hasParserOption(HtmlTagOptions.Scope)) {
            return false;
        }
    }
    return false;
}

private HtmlTreeBuilderState determineTransitionState() {
    HtmlTreeBuilderState targetState = null;
    LOOP: for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element node = stack.get(pos);
        String name = node != null && isHtmlEl(node) ? node.normalName() : "";

        switch (name) {
            case "td":
            case "th":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InCell;
                    break LOOP;
                }
                break;
            case "tr":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InRow;
                    break LOOP;
                }
                break;
            case "tbody":
            case "thead":
            case "tfoot":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InTableBody;
                    break LOOP;
                }
                break;
            case "caption":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InCaption;
                    break LOOP;
                }
                break;
            case "colgroup":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InColumnGroup;
                    break LOOP;
                }
                break;
            case "table":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InTable;
                    break LOOP;
                }
                break;
            case "template":
                if (!isInScope(node)) {
                    HtmlTreeBuilderState tmplState = currentTemplateMode();
                    Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                    targetState = tmplState;
                    break LOOP;
                }
                break;
            case "head":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InHead;
                    break LOOP;
                }
                break;
            case "body":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InBody;
                    break LOOP;
                }
                break;
            case "frameset":
                if (!isInScope(node)) {
                    targetState = HtmlTreeBuilderState.InFrameset;
                    break LOOP;
                }
                break;
            case "html":
                if (!isInScope(node)) {
                    targetState = headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead;
                    break LOOP;
                }
                break;
        }
    }
    return targetState;
}

private void transition(HtmlTreeBuilderState targetState) {
    this.state = targetState;
}

@Override
public void resetInsertionMode() {
    HtmlTreeBuilderState targetState = determineTransitionState();
    transition(targetState);
}