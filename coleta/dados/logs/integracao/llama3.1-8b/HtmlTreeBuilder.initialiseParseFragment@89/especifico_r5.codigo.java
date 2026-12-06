private void configureContext(Element context) {
    if (context != null) {
        String contextName = context.normalName();
        contextElement = new Element(context.tag(), baseUri);
        contextElement.attributes().addAll(context.attributes());
        if (context.ownerDocument() != null)
            doc.quirksMode(context.ownerDocument().quirksMode());

        // normal names
        switch (contextName) {
            case "script":
                configureScriptElement(context);
                break;
            case "plaintext":
                configurePlaintextElement(context);
                break;
            case "template":
                configureTemplateElement(context);
                break;
        }
    }
}

private void configureScriptElement(Element context) {
    if (context.tag().namespace().equals(NamespaceHtml)) {
        configureScriptHtmlElement(context);
    } else if (context.tag().namespace().equals(NamespaceSvg)) {
        configureScriptSvgElement(context);
    }
}

private void configureScriptHtmlElement(Element context) {
    Tag contextTag = context.tag();
    TokeniserState contextState = contextTag.textState();
    if (contextState == null) contextState = TokeniserState.Data;

    tokeniser.transition(contextState);
    fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
    doc.appendChild(contextElement);
    push(fragmentRoot);
    resetInsertionMode();
}

private void configureScriptSvgElement(Element context) {
    // svg script enters script data during document parsing, but fragments start in data so markup creates svg children
    tokeniser.transition(TokeniserState.Data);
}

private void configurePlaintextElement(Element context) {
    if (context.tag().namespace().equals(NamespaceHtml)) {
        tokeniser.transition(TokeniserState.PLAINTEXT);
    }
}

private void configureTemplateElement(Element context) {
    if (context.tag().namespace().equals(NamespaceHtml)) {
        TokeniserState contextState = context.tag().textState();
        if (contextState == null) contextState = TokeniserState.Data;

        tokeniser.transition(contextState);
        fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
        doc.appendChild(contextElement);
        push(fragmentRoot);
        pushTemplateMode(HtmlTreeBuilderState.InTemplate);
        resetInsertionMode();
    }
}

@Override
void initialiseParseFragment(@Nullable Element context) {
    state = HtmlTreeBuilderState.Initial;
    fragmentParsing = true;

    configureContext(context);

    if (context != null) {
        final String contextName = context.normalName();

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

        if (context.tag().namespace().equals(NamespaceHtml) && contextName.equals("noscript")) {
            enterNoscript(fragmentRoot);
        }
    }
}