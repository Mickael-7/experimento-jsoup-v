@Override
void initialiseParseFragment(@Nullable Element context) {
    // context may be null
    state = HtmlTreeBuilderState.Initial;
    fragmentParsing = true;

    Element fragmentRoot = createFragmentRoot(context);
    contextElement = new Element(context.tag(), baseUri);
    contextElement.attributes().addAll(context.attributes());

    // initialise the tokeniser state
    Tag contextTag = contextElement.tag();
    boolean htmlContext = NamespaceHtml.equals(contextTag.namespace());
    TokeniserState contextState = contextTag.textState(); // style, xmp, title, textarea, etc; or custom
    if (contextState == null) contextState = TokeniserState.Data;

    switch (context.normalName()) {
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

    if (htmlContext && context.normalName().equals("noscript")) enterNoscript(fragmentRoot);
}

private Element createFragmentRoot(@Nullable Element context) {
    if (context != null) {
        return new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
    } else {
        return new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
    }
}