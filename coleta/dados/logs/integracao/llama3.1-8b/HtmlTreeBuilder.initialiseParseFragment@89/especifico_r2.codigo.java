private void setupContextForFragment(@Nullable Element context) {
    if (context != null) {
        final String contextName = context.normalName();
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

        if (htmlContext && contextName.equals("noscript")) {
            enterNoscript(fragmentRoot);
        }
    }
}

private void setupEmptyContextForFragment() {
    fragmentParsing = true;
    state = HtmlTreeBuilderState.Initial;
}

private void setupFragmenRoot() {
    fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
}

private void setupFormElement() {
    if (fragmentRoot != null) {
        Element formSearch = fragmentRoot;
        while (formSearch != null) {
            if (formSearch instanceof FormElement) {
                formElement = (FormElement) formSearch;
                break;
            }
            formSearch = formSearch.parent();
        }
    }
}

private void setupNoscript() {
    if (fragmentRoot != null && fragmentRoot.nameIs("noscript")) {
        enterNoscript(fragmentRoot);
    }
}

private void finaliseContext() {
    if (fragmentRoot != null) {
        doc.appendChild(fragmentRoot);
    }
}

@Override
void initialiseParseFragment(@Nullable Element context) {
    setupFragmenRoot();
    setupEmptyContextForFragment();
    setupContextForFragment(context);
    setupFormElement();
    setupNoscript();
    finaliseContext();
}