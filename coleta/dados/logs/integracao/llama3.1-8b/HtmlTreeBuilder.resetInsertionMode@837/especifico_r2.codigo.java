private void resetInsertionMode() {
    HtmlTreeBuilderState originalState = this.state;

    if (stack.size() == 0) { // nothing left of stack, just get to body
        transition(HtmlTreeBuilderState.InBody);
    }

    boolean found = false;
    LOOP: for (int pos = stack.size() - 1; pos >= 0; pos--) {
        boolean last = pos == 0;
        Element node = last && fragmentParsing ? contextElement : stack.get(pos);
        String name = node != null && isHtmlEl(node) ? node.normalName() : "";

        switch (name) {
            case "td":
            case "th":
                if (!last) {
                    transition(HtmlTreeBuilderState.InCell);
                    found = true;
                    break LOOP;
                }
                break;
            case "tr":
                transition(HtmlTreeBuilderState.InRow);
                found = true;
                break LOOP;
            case "tbody":
            case "thead":
            case "tfoot":
                transition(HtmlTreeBuilderState.InTableBody);
                found = true;
                break LOOP;
            case "caption":
                transition(HtmlTreeBuilderState.InCaption);
                found = true;
                break LOOP;
            case "colgroup":
                transition(HtmlTreeBuilderState.InColumnGroup);
                found = true;
                break LOOP;
            case "table":
                transition(HtmlTreeBuilderState.InTable);
                found = true;
                break LOOP;
            case "template":
                HtmlTreeBuilderState tmplState = currentTemplateMode();
                Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                transition(tmplState);
                found = true;
                break LOOP;
            case "head":
                if (!last) {
                    transition(HtmlTreeBuilderState.InHead);
                    found = true;
                    break LOOP;
                }
                break;
            case "body":
                transition(HtmlTreeBuilderState.InBody);
                found = true;
                break LOOP;
            case "frameset":
                transition(HtmlTreeBuilderState.InFrameset);
                found = true;
                break LOOP;
            case "html":
                transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                found = true;
                break LOOP;
        }
        if (last) {
            transition(HtmlTreeBuilderState.InBody);
            found = true;
        }
    }

    if (!found) {
        // https://html.spec.whatwg.org/multipage/parsing.html#the-insertion-mode
        // If the current node is an element in the HTML namespace, then the user agent must pop the current node off the stack.
        if (hasCurrentElement() && isHtmlEl(currentElement())) {
            pop();
        }
    }

    if (originalState != state) {
        markInsertionMode();
    }
}

private boolean process(Token token) {
    if (noscriptState != null && state != HtmlTreeBuilderState.Text)
        return processNoscriptToken(token);
    HtmlTreeBuilderState dispatch = useCurrentOrForeignInsert(token) ? this.state : ForeignContent;
    return dispatch.process(token, this);
}

private boolean processNoscriptToken(Token token) {
    switch (token.type) {
        case StartTag:
            return insertNoscriptStartTag(token.asStartTag());
        case EndTag:
            return closeNoscriptEndTag(token.asEndTag());
        case Comment:
            insertCommentNode(token.asComment());
            return true;
        case Character:
            Token.Character character = token.asCharacter();
            insertCharacterNode(character);
            if (!StringUtil.isBlank(character.getData()))
                framesetOk(false);
            return true;
        case Doctype:
            error(state);
            return false;
        case EOF:
            error(state);
            endNoscript();
            return process(token);
        default:
            Validate.wtf("Unexpected state: " + token.type); // XmlDecl only in XmlTreeBuilder
            return false;
    }
}

private boolean insertNoscriptStartTag(Token.StartTag start) {
    TokeniserState textState = tagFor(start).textState();
    Element el = insertElementFor(start);
    if (textState != null) { // plaintext is intentionally not TagSet-driven and remains plain fallback markup.
        if (start.isSelfClosing()) {
            if (currentElement() == el)
                pop();
        } else {
            tokeniser.transition(textState);
            markInsertionMode();
            transition(HtmlTreeBuilderState.Text);
        }
    }

    framesetOk(false);
    return true;
}

private boolean closeNoscriptEndTag(Token.EndTag end) {
    String name = end.normalName();
    NoscriptState island = Validate.expectNotNull(noscriptState, "Bug: noscript end tag processed with no island state");
    if (name.equals("noscript") && island.boundary != fragmentRoot) {
        endNoscript();
        return true;
    }
    if (!inNoscriptScope(name)) {
        error(state);
        return false;
    }
    if (!currentElementIs(name))
        error(state);
    popStackToClose(name);
    return true;
}

private boolean inNoscriptScope(String name) {
    NoscriptState state = noscriptState;
    if (state == null)
        return false;
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (el == state.boundary)
            return false;
        if (el.nameIs(name))
            return true;
    }
    return false;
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