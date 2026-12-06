@Override
void initialiseParseFragment(@Nullable Element context) {
    state = HtmlTreeBuilderState.Initial;
    fragmentParsing = true;

    setupContextElement(context);
    setupTokeniserState(context);
    setupFragmentRoot();
    setupFormElement(context);
    setupFormattingElements();
    setupInsertionMode();
}

private void setupContextElement(@Nullable Element context) {
    if (context != null) {
        final String contextName = context.normalName();
        contextElement = new Element(context.tag(), baseUri);
        contextElement.attributes().addAll(context.attributes());
        if (context.ownerDocument() != null) {
            doc.quirksMode(context.ownerDocument().quirksMode());
        }
    }
}

private void setupTokeniserState(@Nullable Element context) {
    if (context != null) {
        Tag contextTag = contextElement != null ? contextElement.tag() : null;
        boolean htmlContext = contextTag != null && NamespaceHtml.equals(contextTag.namespace());
        TokeniserState contextState = contextTag != null ? contextTag.textState() : TokeniserState.Data;

        if (contextState == null) {
            contextState = TokeniserState.Data;
        }

        switch (contextName()) {
            case "script":
                if (htmlContext) {
                    contextState = TokeniserState.ScriptData;
                } else if (NamespaceSvg.equals(contextTag.namespace())) {
                    contextState = TokeniserState.Data;
                }
                break;
            case "plaintext":
                if (htmlContext) {
                    contextState = TokeniserState.PLAINTEXT;
                }
                break;
            case "template":
                if (htmlContext) {
                    contextState = TokeniserState.Data;
                    pushTemplateMode(HtmlTreeBuilderState.InTemplate);
                }
                break;
        }

        tokeniser.transition(contextState);
    }
}

private String contextName() {
    return contextElement != null ? contextElement.normalName() : "";
}

private void setupFragmentRoot() {
    fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
    doc.appendChild(contextElement);
    push(fragmentRoot);
}

private void setupFormElement(@Nullable Element context) {
    Element formSearch = context;
    while (formSearch != null) {
        if (formSearch instanceof FormElement) {
            formElement = (FormElement) formSearch;
            break;
        }
        formSearch = formSearch.parent();
    }
}

private void setupFormattingElements() {
    formattingElements = new ArrayList<>();
}

private void setupInsertionMode() {
    resetInsertionMode();
}