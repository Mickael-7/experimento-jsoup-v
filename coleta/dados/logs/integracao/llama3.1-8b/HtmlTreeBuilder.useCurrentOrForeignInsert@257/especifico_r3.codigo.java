private boolean useCurrentOrForeignInsert(Token token) {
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

private boolean isMathmlTextIntegration(Element el) {
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
            && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
}

private boolean isHtmlIntegration(Element el) {
    return Parser.NamespaceSvg.equals(el.tag().namespace()) 
            && StringUtil.in(el.tagName(), TagSvgHtmlIntegration);
}

private boolean isMathmlTextIntegrationOrHtmlIntegration(Element el) {
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
            && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration))
        || (Parser.NamespaceSvg.equals(el.tag().namespace()) 
            && StringUtil.in(el.tagName(), TagSvgHtmlIntegration));
}

private boolean isHtmlElement(Element el) {
    return NamespaceHtml.equals(el.tag().namespace());
}

private boolean isHtmlEl(Element el, String[] allowedTags) {
    return isHtmlElement(el) && StringUtil.inSorted(el.normalName(), allowedTags);
}

private boolean useCurrentOrForeignInsert(Token token) {
    if (stack.isEmpty())
        return true;
    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    if (isHtmlElement(el)) {
        // HTML element
        return true;
    } else if (isMathmlTextIntegrationOrHtmlIntegration(el)) {
        // MathML text integration point or HTML integration point
        if (token.isStartTag()) {
            return true;
        } else if (token.isCharacter()) {
            return true;
        }
    }

    return token.isEOF();
}

private boolean useCurrentOrForeignInsert(Token token) {
    if (stack.isEmpty())
        return true;
    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    if (isHtmlElement(el)) {
        // HTML element
        return true;
    } else if (isMathmlTextIntegrationOrHtmlIntegration(el)) {
        // MathML text integration point or HTML integration point
        return true;
    }

    return token.isEOF();
}

private void doInsertElement(Element el) {
    if (isHtmlElement(el)) {
        // HTML element
        enforceStackDepthLimit();

        if (formElement != null && isHtmlEl(el, TagFormListed))
            formElement.addElement(el); // connect form controls to their form element

        // in HTML, the xmlns attribute if set must match what the parser set the tag's namespace to
        if (parser.getErrors().canAddError() && el.hasAttr("xmlns") && !el.attr("xmlns").equals(el.tag().namespace()))
            error("Invalid xmlns attribute [%s] on tag [%s]", el.attr("xmlns"), el.tagName());

        insertNode(el, currentElOrDoc());
        push(el);
    } else {
        // Not an HTML element
        if (isHtmlEl(el, TagSvgHtmlIntegration)) {
            insertNode(el, currentElOrDoc());
            push(el);
        } else {
            // Foreign element
            insertNode(el, currentElOrDoc());
            push(el);
        }
    }
}

private void insertNode(Node node, Element target) {
    if (isHtmlElement(target)) {
        // HTML element
        if (fosterInserts && isHtmlEl(target, InTableFoster))
            insertInFosterParent(node);
        else
            insertionTarget(target).appendChild(node);
    } else {
        // Not an HTML element
        if (isHtmlEl(target, TagSvgHtmlIntegration)) {
            insertionTarget(target).appendChild(node);
        } else {
            // Foreign element
            insertionTarget(target).appendChild(node);
        }
    }
}