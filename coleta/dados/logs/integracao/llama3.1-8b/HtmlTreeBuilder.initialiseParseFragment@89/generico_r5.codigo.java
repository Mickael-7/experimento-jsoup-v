@Override
void initialiseParseFragment(@Nullable Element context) {
    // context may be null
    HtmlTreeBuilderState initialState = HtmlTreeBuilderState.Initial;
    fragmentParsing = true;

    if (context != null) {
        final String contextName = context.normalName();
        contextElement = new Element(context.tag(), baseUri);
        contextElement.attributes().addAll(context.attributes());
        if (context.ownerDocument() != null) // quirks setup:
            doc.quirksMode(context.ownerDocument().quirksMode());

        // initialise the tokeniser state
        Tag contextTag = contextElement.tag();
        boolean htmlContext = NamespaceHtml.equals(contextTag.namespace());
        TokeniserState contextState = contextTag.textState(); // style, xmp, title, textarea, etc; or custom
        if (contextState == null) contextState = TokeniserState.Data;

        switch (contextName) {
            case "script":
                if (htmlContext) {
                    contextState = TokeniserState.ScriptData;
                } else if (NamespaceSvg.equals(contextTag.namespace())) {
                    // svg script enters script data during document parsing, but fragments start in data so markup creates svg children
                    contextState = TokeniserState.Data;
                }
                break;
            case "plaintext":
                if (htmlContext) contextState = TokeniserState.PLAINTEXT;
                break;
            case "template":
                if (htmlContext) {
                    contextState = TokeniserState.Data;
                    pushTemplateMode(HtmlTreeBuilderState.InTemplate);
                }
                break;
        }
        tokeniser.transition(contextState);
        fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
        doc.appendChild(contextElement);
        push(fragmentRoot);
        resetInsertionMode();

        // setup form element to nearest form on context (up ancestor chain). ensures form controls are associated
        // with form correctly
        Element formSearch = context;
        while (formSearch != null) {
            if (formSearch instanceof FormElement) {
                formElement = (FormElement) formSearch;
                break;
            }
            formSearch = formSearch.parent();
        }

        if (htmlContext && contextName.equals("noscript")) enterNoscript(fragmentRoot);
    }

    state = initialState;
}

/**
 * Resets the insertion mode by searching up the stack for an appropriate insertion mode.
 */
private void resetInsertionMode() {
    // https://html.spec.whatwg.org/multipage/parsing.html#the-insertion-mode
    HtmlTreeBuilderState origState = this.state;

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
    state = origState;
}

/**
 * Pops HTML elements off the stack according to the implied end tag rules
 * @param thorough if we are thorough (includes table elements etc) or not
 */
void generateImpliedEndTags(String excludeTag) {
    while (hasCurrentElement() && currentElement().tag().hasParserOption(HtmlTagOptions.ImpliedEnd)) {
        if (excludeTag != null && currentElementIs(excludeTag))
            break;
        pop();
    }
}

/**
 * Pops HTML elements off the stack according to the implied end tag rules
 * @param thorough if we are thorough (includes table elements etc) or not
 */
void generateImpliedEndTags(boolean thorough) {
    final int option = thorough ? HtmlTagOptions.ThoroughImpliedEnd : HtmlTagOptions.ImpliedEnd;
    while (true) {
        if (!hasCurrentElement()) break;
        Tag tag = currentElement().tag();
        if (!tag.hasParserOption(option))
            break;
        pop();
    }
}

/**
 * Pops table elements off the stack according to the implied end tag rules
 */
void generateImpliedEndTagsForTable() {
    generateImpliedEndTags(true);
}

/**
 * Pops HTML elements off the stack according to the implied end tag rules
 * @param thorough if we are thorough (includes table elements etc) or not
 */
void generateImpliedEndTags(String excludeTag) {
    generateImpliedEndTags(excludeTag, HtmlTagOptions.ImpliedEnd);
}

/**
 * Pops HTML elements off the stack according to the implied end tag rules
 * @param thorough if we are thorough (includes table elements etc) or not
 * @param option the parser option to apply
 */
void generateImpliedEndTags(String excludeTag, int option) {
    while (hasCurrentElement() && currentElement().tag().hasParserOption(option)) {
        if (excludeTag != null && currentElementIs(excludeTag))
            break;
        pop();
    }
}

/**
 * Pops HTML elements off the stack according to the implied end tag rules
 * @param thorough if we are thorough (includes table elements etc) or not
 */
void generateImpliedEndTags(boolean thorough) {
    generateImpliedEndTags(thorough, HtmlTagOptions.ImpliedEnd);
}

/**
 * Pops HTML elements off the stack according to the implied end tag rules
 * @param thorough if we are thorough (includes table elements etc) or not
 * @param option the parser option to apply
 */
void generateImpliedEndTags(boolean thorough, int option) {
    final int optionValue = thorough ? HtmlTagOptions.ThoroughImpliedEnd : option;
    while (true) {
        if (!hasCurrentElement()) break;
        Tag tag = currentElement().tag();
        if (!tag.hasParserOption(optionValue))
            break;
        pop();
    }
}

/**
 * Pops table elements off the stack according to the implied end tag rules
 */
void generateImpliedEndTagsForTable() {
    generateImpliedEndTags(true, HtmlTagOptions.ThoroughImpliedEnd);
}

/**
 * Closes the active noscript subtree and restores isolated parser state.
 */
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

/**
 * Finds the active noscript boundary on the stack by identity.
 */
private int noscriptBoundaryIndex(NoscriptState state) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        if (stack.get(pos) == state.boundary)
            return pos;
    }
    return -1;
}

/**
 * Restores parser-global state from the active noscript island.
 */
private void restoreNoscriptState() {
    NoscriptState state = Validate.expectNotNull(noscriptState, "Bug: no noscript island state to restore");
    noscriptState = null;
    setFormElement(state.savedFormElement);
}

/**
 * Inserts a start tag inside a noscript island as plain markup.
 */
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

/**
 * Closes an island element if it matches above the current noscript boundary.
 */
private boolean closeNoscriptEndTag(Token.EndTag end) {
    String name = end.normalName();
    Noscript