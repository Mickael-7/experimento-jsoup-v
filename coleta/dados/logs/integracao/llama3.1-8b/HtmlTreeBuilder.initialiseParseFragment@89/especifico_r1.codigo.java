private void initialiseParseFragment(@Nullable Element context) {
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

private void resetInsertionMode() {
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
    if (state != origState) {
        markInsertionMode();
    }
}

private void markInsertionMode() {
    originalState = state;
}

private void resetParseFragment() {
    fragmentParsing = false;
    contextElement = null;
    fragmentRoot = null;
    push(new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri));
}

private void setupForFragmentParsing(Element context) {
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
}

private void setupForFragmentParsing() {
    resetParseFragment();
    tokeniser.transition(TokeniserState.Data);
    fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
}

private void prepareForFragmentParsing() {
    fragmentParsing = true;
    contextElement = null;
    fragmentRoot = null;
    push(new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri));
    tokeniser.transition(TokeniserState.Data);
}

private void prepareForFragmentParsing(Element context) {
    fragmentParsing = true;
    contextElement = new Element(context.tag(), baseUri);
    contextElement.attributes().addAll(context.attributes());
    if (context.ownerDocument() != null) // quirks setup:
        doc.quirksMode(context.ownerDocument().quirksMode());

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
    fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
    doc.appendChild(contextElement);
}

private void prepareForFragmentParsingNoContext() {
    resetParseFragment();
    tokeniser.transition(TokeniserState.Data);
    fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
}

public class HtmlTreeBuilder extends TreeBuilder {
    // ...

    private void doInsertElement(Element el) {
        enforceStackDepthLimit();

        if (formElement != null && isHtmlEl(el, TagFormListed))
            formElement.addElement(el); // connect form controls to their form element

        // in HTML, the xmlns attribute if set must match what the parser set the tag's namespace to
        if (parser.getErrors().canAddError() && el.hasAttr("xmlns") && !el.attr("xmlns").equals(el.tag().namespace()))
            error("Invalid xmlns attribute [%s] on tag [%s]", el.attr("xmlns"), el.tagName());

        insertNode(el, currentElOrDoc());
        push(el);
    }

    private void insertNode(Node node, Element target) {
        if (fosterInserts && isHtmlEl(target, InTableFoster))
            insertInFosterParent(node);
        else
            insertionTarget(target).appendChild(node);
    }

    private void insertInFosterParent(Node node) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element