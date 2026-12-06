@Override
void initialiseParseFragment(@Nullable Element context) {
    // context may be null
    state = HtmlTreeBuilderState.Initial;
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
}

private void initialiseParseFragmentImpl(@Nullable Element context) {
    // context may be null
    state = HtmlTreeBuilderState.Initial;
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
}

@Override
void initialiseParseFragment(@Nullable Element context) {
    initialiseParseFragmentImpl(context);
}

private void resetInsertionModeImpl(boolean thorough) {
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
    if (thorough) generateImpliedEndTags(true);
    else generateImpliedEndTags(false);
    return state != origState;
}

@Override
void resetInsertionMode() {
    resetInsertionModeImpl(false);
}

private void resetInsertionModeImpl() {
    resetInsertionModeImpl(false);
}

@Override
void resetInsertionMode() {
    resetInsertionModeImpl();
}

private void pushTemplateMode(HtmlTreeBuilderState state) {
    tmplInsertMode.add(state);
}

private void pushTemplateModeImpl(HtmlTreeBuilderState state) {
    pushTemplateMode(state);
}

@Override
void pushTemplateMode(HtmlTreeBuilderState state) {
    pushTemplateModeImpl(state);
}

private void popTemplateModeImpl() {
    if (tmplInsertMode.size() > 0) {
        return tmplInsertMode.remove(tmplInsertMode.size() - 1);
    } else {
        return null;
    }
}

@Override
HtmlTreeBuilderState popTemplateMode() {
    return popTemplateModeImpl();
}

private void clearFormattingElementsToLastMarkerImpl() {
    while (!formattingElements.isEmpty()) {
        Element el = removeLastFormattingElement();
        if (el == null)
            break;
    }
}

@Override
void clearFormattingElementsToLastMarker() {
    clearFormattingElementsToLastMarkerImpl();
}

private void pushActiveFormattingElementsImpl(Element in) {
    checkActiveFormattingElements(in);
    addFormattingElement(formattingElements.size(), in);
}

@Override
void pushActiveFormattingElements(Element in) {
    pushActiveFormattingElementsImpl(in);
}

private void removeLastFormattingElementImpl() {
    int size = formattingElements.size();
    if (size > 0)
        return formattingElements.remove(size - 1);
    else
        return null;
}

@Override
@Nullable
Element removeLastFormattingElement() {
    return removeLastFormattingElementImpl();
}

private void replaceFormattingElementImpl(Element out, Element in, Element bookmark) {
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

@Override
void replaceFormattingElement(Element out, Element in, Element bookmark) {
    replaceFormattingElementImpl(out, in, bookmark);
}

private void reconstructFormattingElementsImpl() {
    Element last = lastFormattingElement();
    if (last == null || onStack(last))
        return;

    Element entry = last;
    int size = formattingElements.size();
    int ceil = size - MaxUsedFormattingElements; if (ceil < 0) ceil = 0;