private boolean useCurrentOrForeignInsert(Token token) {
    // https://html.spec.whatwg.org/multipage/parsing.html#tree-construction
    // If the stack of open elements is empty
    if (stack.isEmpty())
        return true;
    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns))
        return true;

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag()
                && !"mglyph".equals(token.asStartTag().normalName)
                && !"malignmark".equals(token.asStartTag().normalName))
                return true;
        if (token.isCharacter())
                return true;
    }
    // If the adjusted current node is a MathML annotation-xml element and the token is a start tag whose tag name is "svg"
    if (Parser.NamespaceMathml.equals(ns)
        && el.nameIs("annotation-xml")
        && token.isStartTag()
        && "svg".equals(token.asStartTag().normalName))
        return true;

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el)
        && (token.isStartTag() || token.isCharacter()))
        return true;

    // If the token is an end-of-file token
    return token.isEOF();
}

private boolean useForeignInsert(Token token) {
    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(adjustedCurrentElement()) && (token.isStartTag() || token.isCharacter()))
        return true;

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(adjustedCurrentElement()) && (token.isStartTag() || token.isCharacter()))
        return true;

    // If the token is an end-of-file token
    return token.isEOF();
}

private boolean useCurrentInsert(Token token) {
    // If the stack of open elements is not empty
    if (!stack.isEmpty())
        return true;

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

/** Tests if an element is in the HTML namespace. */
static boolean isHtmlEl(Element el) {
    return NamespaceHtml.equals(el.tag().namespace());
}

/** Tests if an HTML element has the supplied normal name. */
static boolean isHtmlEl(Element el, String normalName) {
    return isHtmlEl(el) && el.normalName().equals(normalName);
}

/** Tests if an HTML element has one of the supplied sorted normal names. */
static boolean isHtmlEl(Element el, String[] normalNames) {
    return isHtmlEl(el) && inSorted(el.normalName(), normalNames);
}

static boolean isHtmlIntegration(Element el) {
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
        if (encoding.equals("text/html") || encoding.equals("application/xhtml+xml"))
            return true;
    }
    // note using .tagName for case-sensitive hit here of foreignObject
    return Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}

private boolean process(Token token, HtmlTreeBuilderState state) {
    return state.process(token, this);
}

private boolean isCurrentInsert(Token token) {
    return useCurrentInsert(token);
}

private boolean isForeignInsert(Token token) {
    return useForeignInsert(token);
}

private boolean isCurrentOrForeignInsert(Token token) {
    return useCurrentOrForeignInsert(token);
}

private boolean isCurrentOrForeignInsert(Token token, boolean current) {
    if (current) {
        return isCurrentInsert(token);
    } else {
        return isForeignInsert(token);
    }
}

private boolean isCurrentOrForeignInsert(Token token, boolean current, boolean foreign) {
    if (current) {
        return isCurrentInsert(token);
    } else if (foreign) {
        return isForeignInsert(token);
    } else {
        return useCurrentOrForeignInsert(token);
    }
}

private boolean useCurrentOrForeignInsert(Token token, boolean current, boolean foreign) {
    if (current) {
        return useCurrentInsert(token);
    } else if (foreign) {
        return useForeignInsert(token);
    } else {
        return useCurrentOrForeignInsert(token);
    }
}

private boolean useCurrentOrForeignInsert(Token token, boolean current, boolean foreign, boolean ignoreHtml) {
    if (ignoreHtml) {
        return useCurrentOrForeignInsert(token);
    } else {
        return useCurrentOrForeignInsert(token, current, foreign);
    }
}

private boolean isCurrentOrForeignInsert(Token token, boolean ignoreHtml) {
    if (ignoreHtml) {
        return useCurrentOrForeignInsert(token);
    } else {
        return isCurrentOrForeignInsert(token);
    }
}

boolean useCurrentOrForeignInsert(Token token) {
    // https://html.spec.whatwg.org/multipage/parsing.html#tree-construction
    // If the stack of open elements is empty
    if (stack.isEmpty())
        return true;
    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns))
        return true;

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag()
                && !"mglyph".equals(token.asStartTag().normalName)
                && !"malignmark".equals(token.asStartTag().normalName))
                return true;
        if (token.isCharacter())
                return true;
    }
    // If the adjusted current node is a MathML annotation-xml element and the token is a start tag whose tag name is "svg"
    if (Parser.NamespaceMathml.equals(ns)
        && el.nameIs("annotation-xml")
        && token.isStartTag()
        && "svg".equals(token.asStartTag().normalName))
        return true;

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el)
        && (token.isStartTag() || token.isCharacter()))
        return true;

    // If the token is an end-of-file token
    return token.isEOF();
}

private void transition(HtmlTreeBuilderState state) {
    this.state = state;
}

private void transition(HtmlTreeBuilderState state, boolean current, boolean foreign) {
    if (current) {
        if (isCurrentInsert(tokeniser.charPending)) {
            this.state = state;
        } else {
            error("Error");
        }
    } else if (foreign) {
        if (isForeignInsert(tokeniser.charPending)) {
            this.state = state;
        } else {
            error("Error");
        }
    } else {
        if (isCurrentOrForeignInsert(tokeniser.charPending)) {
            this.state = state;
        } else {
            error("Error");
        }
    }
}

private void transition(HtmlTreeBuilderState state, boolean current, boolean foreign, boolean ignoreHtml) {
    if (ignoreHtml) {
        if (isCurrentOrForeignInsert(tokeniser.charPending)) {
            this.state = state;
        } else {
            error("Error");
        }
    } else {
        if (isCurrentOrForeignInsert(tokeniser.charPending, current, foreign)) {
            this.state = state;
        } else {
            error("Error");
        }
    }
}

private void transition(HtmlTreeBuilderState state, boolean current, boolean foreign,