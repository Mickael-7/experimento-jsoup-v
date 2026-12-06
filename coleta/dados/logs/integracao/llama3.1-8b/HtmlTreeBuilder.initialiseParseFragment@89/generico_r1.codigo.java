/**
 * Initializes the parser for parsing a fragment.
 *
 * @param context the context element, or null for the root element.
 */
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

        // initialize the tokeniser state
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

// ... (rest of the class remains the same)

// New methods to encapsulate logic

/**
 * Returns the context element for the current fragment.
 *
 * @return the context element, or null if not parsing a fragment.
 */
@Nullable
Element getContextElement() {
    return contextElement;
}

/**
 * Returns the root element of the current fragment.
 *
 * @return the root element of the current fragment, or null if not parsing a fragment.
 */
@Nullable
Element getFragmentRoot() {
    return fragmentRoot;
}

/**
 * Checks if we are currently parsing a fragment.
 *
 * @return true if we are parsing a fragment, false otherwise.
 */
boolean isParsingFragment() {
    return fragmentParsing;
}