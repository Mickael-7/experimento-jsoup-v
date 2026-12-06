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

    // New method to check if the context is valid
    checkContext(context);

    // New method to check if the current state is valid
    checkCurrentState();
}

private void checkContext(@Nullable Element context) {
    if (context != null && !context.isHtmlElement()) {
        throw new IllegalStateException("Context is not an HTML element");
    }
}

private void checkCurrentState() {
    if (state != HtmlTreeBuilderState.Initial) {
        throw new IllegalStateException("Current state is not Initial");
    }
}