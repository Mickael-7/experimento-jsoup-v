/**
 * Resets the insertion mode by searching up the stack for an appropriate insertion mode.
 */
private boolean resetInsertionMode() {
    final HtmlTreeBuilderState origState = this.state;

    if (stack.size() == 0) { // nothing left of stack, just get to body
        transition(HtmlTreeBuilderState.InBody);
    }

    int pos = stack.size() - 1;
    Element node = stack.get(pos);
    String name = node != null && isHtmlEl(node) ? node.normalName() : "";

    while (pos >= 0) {
        switch (name) {
            case "td":
            case "th":
                if (pos == 0) {
                    transition(HtmlTreeBuilderState.InCell);
                }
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
                if (pos == 0) {
                    transition(HtmlTreeBuilderState.InHead);
                }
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
        }

        if (pos == 0) {
            break;
        }

        pos--;
        node = stack.get(pos);
        name = node != null && isHtmlEl(node) ? node.normalName() : "";
    }

    return state != origState;
}

/**
 * Places the body back onto the stack and moves to InBody, for cases in AfterBody / AfterAfterBody when more content comes
 */
private void resetBody() {
    if (!onStack("body")) {
        stack.add(doc.body()); // not onNodeInserted, as already seen
    }
    transition(HtmlTreeBuilderState.InBody);
}

/**
 * Tests whether an element is on the stack before a scope boundary.
 *
 * @param target the element to check
 * @return true if the element is on the stack before a scope boundary, false otherwise
 */
private boolean inScope(Element target) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (el == target) return true;
        if (el.tag().hasParserOption(HtmlTagOptions.Scope)) return false;
    }
    return false;
}

/**
 * Tests if there is some element on the stack that is not in the provided set.
 *
 * @param allowedTags the allowed tags
 * @return true if there is some element on the stack that is not in the provided set, false otherwise
 */
private boolean onStackNot(String[] allowedTags) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        final String elName = stack.get(pos).normalName();
        if (!inSorted(elName, allowedTags))
            return true;
    }
    return false;
}

/**
 * Tests if the target element is in the requested scope.
 *
 * @param targetName the target element name
 * @param boundaryOptions the boundary options
 * @return true if the target element is in the requested scope, false otherwise
 */
private boolean inSpecificScope(String targetName, int boundaryOptions) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        Tag tag = el.tag();
        if (isHtmlEl(el) && el.normalName().equals(targetName))
            return true;
        if (tag.hasParserOption(boundaryOptions))
            return false;
    }
    return false;
}

/**
 * Tests if any heading element is in scope.
 *
 * @return true if any heading element is in scope, false otherwise
 */
private boolean hasHeadingInScope() {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        Tag tag = el.tag();
        if (isHtmlEl(el, Headings))
            return true;
        if (tag.hasParserOption(HtmlTagOptions.Scope))
            return false;
    }
    return false;
}

/**
 * Tests if there is an HTML element with the given name on the stack.
 *
 * @param elName the element name
 * @return the element if found, null otherwise
 */
private Element getFromStack(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element next = stack.get(pos);
        if (isHtmlEl(next, elName)) {
            return next;
        }
    }
    return null;
}

/**
 * Tests if there is an HTML element with the given name on the stack, ignoring namespace.
 *
 * @param elName the element name
 * @return the element if found, null otherwise
 */
private Element getFromStackAnyNamespace(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element next = stack.get(pos);
        if (next.nameIs(elName)) {
            return next;
        }
    }
    return null;
}

/**
 * Pops the stack until the given HTML element is removed.
 *
 * @param elName the element name
 * @return the element if found, null otherwise
 */
private Element popStackToClose(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elName)) {
            return el;
        }
    }
    return null;
}

/**
 * Pops the stack until one of the given HTML elements is removed.
 *
 * @param elNames the element names
 */
private void popStackToClose(String... elNames) { // elnames is sorted, comes from Constants
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elNames)) {
            break;
        }
    }
}

/**
 * Pops the stack until one of the given HTML elements is removed, ignoring namespace.
 *
 * @param elNames the element names
 */
private void popStackToCloseAnyNamespace(String... elNames) { // elnames is sorted, comes from Constants
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (el.nameIs(elNames)) {
            break;
        }
    }
}

/**
 * Pops the stack until an element with the supplied name is removed, irrespective of namespace.
 *
 * @param elName the element name
 * @return the element if found, null otherwise
 */
private Element popStackToCloseAnyNamespace(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (el.nameIs(elName)) {
            return el;
        }
    }
    return null;
}

/**
 * Pops the stack until an element with the supplied name is removed.
 *
 * @param elName the element name
 * @return the element if found, null otherwise
 */
private Element popStackToClose(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elName)) {
            return el;
        }
    }
    return null;
}

/**
 * Pops the stack until one of the given HTML elements is removed.
 *
 * @param elNames the element names
 */
private void popStackToClose(String... elNames) { // elnames is sorted, comes from Constants
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elNames)) {
            break;
        }
    }
}

/**
 * Pops the stack until an element with the supplied name is removed.
 *
 * @param elName the element name
 */
private void popStackToClose(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elName)) {
            break;
        }
    }
}

/**
 * Pops the stack until one of the given HTML elements is removed.
 *
 * @param elNames the element names
 */
private void popStackToClose(String... elNames) { // elnames is sorted, comes from Constants
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elNames)) {
            break;
        }
    }
}

/**
 * Pops the stack until an element with the supplied name is removed.
 *
 * @param elName the element name
 */
private void popStackToClose(String elName) {
    for (int pos = stack.size() -