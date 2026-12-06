@Override
Token readToken() {
    // the spec processes Data characters individually; return leading whitespace first
    // so that the current insertion mode handles it, before following text takes another route
    if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
        switch (state) {
            case Initial:
            case BeforeHtml:
            case BeforeHead:
            case InHead:
            case AfterHead:
            case InColumnGroup:
            case AfterBody:
            case AfterAfterBody:
            case AfterAfterFrameset:
                return tokeniser.readWhitespace();
        }
    }

    // If the adjusted current node is an HTML element in the MathML namespace
    if (isHtmlEl(adjustedCurrentElement()) && Parser.NamespaceMathml.equals(adjustedCurrentElement().tag().namespace())) {
        // If the token is a character token
        if (tokeniser.charPending().isCharacter()) {
            // If the character token is a line break
            if (tokeniser.charPending().isLineBreak()) {
                // If the current node is a MathML text integration point and the token is a character token
                if (isMathmlTextIntegration(adjustedCurrentElement())) {
                    // Read the line break character token
                    tokeniser.read();
                    // Return the token
                    return tokeniser.read();
                }
            } else {
                // Read the character token
                tokeniser.read();
            }
        } else {
            // Read the token
            tokeniser.read();
        }
    } else {
        // Read the token
        tokeniser.read();
    }

    // Return the token
    return tokeniser.read();
}

private boolean useCurrentOrForeignInsert(Token token) {
    // If the stack of open elements is empty
    if (stack.isEmpty()) {
        return true;
    }

    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns)) {
        return true;
    }

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag() && !"mglyph".equals(token.asStartTag().normalName) && !"malignmark".equals(token.asStartTag().normalName)) {
            return true;
        }
        if (token.isCharacter()) {
            return true;
        }
    }

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el) && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    // If the token is an end-of-file token
    return token.isEOF();
}

private boolean processNoscriptToken(Token token) {
    switch (token.type) {
        case StartTag:
            return insertNoscriptStartTag(token.asStartTag());
        case EndTag:
            return closeNoscriptEndTag(token.asEndTag());
        case Comment:
            insertCommentNode(token.asComment());
            return true;
        case Character:
            Token.Character character = token.asCharacter();
            insertCharacterNode(character);
            if (!StringUtil.isBlank(character.getData())) {
                framesetOk(false);
            }
            return true;
        case Doctype:
            error(state);
            return false;
        case EOF:
            error(state);
            endNoscript();
            return process(token);
        default:
            Validate.wtf("Unexpected state: " + token.type); // XmlDecl only in XmlTreeBuilder
            return false;
    }
}

private boolean insertNoscriptStartTag(Token.StartTag start) {
    TokeniserState textState = tagFor(start).textState();
    Element el = insertElementFor(start);
    if (textState != null) { // plaintext is intentionally not TagSet-driven and remains plain fallback markup.
        if (start.isSelfClosing()) {
            if (currentElement() == el) {
                pop();
            }
        } else {
            tokeniser.transition(textState);
            markInsertionMode();
            transition(HtmlTreeBuilderState.Text);
        }
    }

    framesetOk(false);
    return true;
}

private boolean closeNoscriptEndTag(Token.EndTag end) {
    String name = end.normalName();
    NoscriptState island = Validate.expectNotNull(noscriptState, "Bug: noscript end tag processed with no island state");
    if (name.equals("noscript") && island.boundary != fragmentRoot) {
        endNoscript();
        return true;
    }
    if (!inNoscriptScope(name)) {
        error(state);
        return false;
    }
    if (!currentElementIs(name)) {
        error(state);
    }
    popStackToClose(name);
    return true;
}

private boolean useCurrentOrForeignInsert(Token token) {
    // https://html.spec.whatwg.org/multipage/parsing.html#tree-construction
    // If the stack of open elements is empty
    if (stack.isEmpty()) {
        return true;
    }

    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns)) {
        return true;
    }

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag() && !"mglyph".equals(token.asStartTag().normalName) && !"malignmark".equals(token.asStartTag().normalName)) {
            return true;
        }
        if (token.isCharacter()) {
            return true;
        }
    }

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el) && (token.isStartTag() || token.isCharacter())) {
        return true;
    }

    // If the token is an end-of-file token
    return token.isEOF();
}

private boolean isMathmlTextIntegration(Element el) {
    /*
    A node is a MathML text integration point if it is one of the following elements:
    A MathML mi element
    A MathML mo element
    A MathML mn element
    A MathML ms element
    A MathML mtext element
     */
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
            && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
}

private boolean isHtmlIntegration(Element el) {
    /*
    A node is an HTML integration point if it is one of the following elements:
    A MathML annotation-xml element whose start tag token had an attribute with the name "encoding" whose value was an ASCII case-insensitive match for the string "text/html"
    A MathML annotation-xml element whose start tag token had an attribute with the name "encoding" whose value was an ASCII case-insensitive match for the string "application/xhtml+xml"
    An SVG foreignObject element
    An SVG desc element
    An SVG title element
     */
    if (Parser.NamespaceMathml.equals(el.tag().namespace())
            && el.nameIs("annotation-xml")) {
        String encoding = Normalizer.asciiLowerCase(el.attr("encoding"));
        if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml")) {
            return true;
        }
    }
    // note using .tagName for case-sensitive hit here of foreignObject
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}