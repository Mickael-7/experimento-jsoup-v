@Override
void initialiseParseFragment(@Nullable Element context) {
    state = HtmlTreeBuilderState.Initial;
    fragmentParsing = true;

    if (context != null) {
        String contextName = context.normalName();
        contextElement = new Element(context.tag(), baseUri);
        contextElement.attributes().addAll(context.attributes());
        if (context.ownerDocument() != null) {
            doc.quirksMode(context.ownerDocument().quirksMode());
        }

        Tag contextTag = contextElement.tag();
        boolean htmlContext = NamespaceHtml.equals(contextTag.namespace());
        TokeniserState contextState = contextTag.textState(); // style, xmp, title, textarea, etc; or custom
        if (contextState == null) {
            contextState = TokeniserState.Data;
        }

        setupContextStateBasedOnTag(contextName, htmlContext, contextState);

        tokeniser.transition(contextState);
        fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
        doc.appendChild(contextElement);
        push(fragmentRoot);
        resetInsertionMode();

        setupFormElementFromContext(context);
    }
}

private void setupContextStateBasedOnTag(String contextName, boolean htmlContext, TokeniserState contextState) {
    switch (contextName) {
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
}

private void setupFormElementFromContext(Element context) {
    Element formSearch = context;
    while (formSearch != null) {
        if (formSearch instanceof FormElement) {
            formElement = (FormElement) formSearch;
            break;
        }
        formSearch = formSearch.parent();
    }
}