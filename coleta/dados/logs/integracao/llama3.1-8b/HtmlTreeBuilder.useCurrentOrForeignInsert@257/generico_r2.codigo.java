private HtmlTreeBuilderState useCurrentOrForeignInsert(Token token) {
    // https://html.spec.whatwg.org/multipage/parsing.html#tree-construction
    // If the stack of open elements is empty
    if (stack.isEmpty())
        return this.state;

    final Element el = adjustedCurrentElement();
    final String ns = el.tag().namespace();

    // If the adjusted current node is an element in the HTML namespace
    if (NamespaceHtml.equals(ns))
        return this.state;

    // If the adjusted current node is a MathML text integration point and the token is a start tag whose tag name is neither "mglyph" nor "malignmark"
    // If the adjusted current node is a MathML text integration point and the token is a character token
    if (isMathmlTextIntegration(el)) {
        if (token.isStartTag()
                && !"mglyph".equals(token.asStartTag().normalName)
                && !"malignmark".equals(token.asStartTag().normalName))
                return this.state;
        if (token.isCharacter())
                return this.state;
    }
    // If the adjusted current node is a MathML annotation-xml element and the token is a start tag whose tag name is "svg"
    if (Parser.NamespaceMathml.equals(ns)
        && el.nameIs("annotation-xml")
        && token.isStartTag()
        && "svg".equals(token.asStartTag().normalName))
        return this.state;

    // If the adjusted current node is an HTML integration point and the token is a start tag
    // If the adjusted current node is an HTML integration point and the token is a character token
    if (isHtmlIntegration(el)
        && (token.isStartTag() || token.isCharacter()))
        return this.state;

    // If the token is an end-of-file token
    return this.state;
}

private boolean isMathmlTextIntegration(Element el) {
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
        && StringUtil.inSorted(el.normalName(), TagMathMlTextIntegration));
}

private boolean isHtmlIntegration(Element el) {
    return (Parser.NamespaceMathml.equals(el.tag().namespace())
        && el.nameIs("annotation-xml") && (el.attr("encoding").equals("text/html") || el.attr("encoding").equals("application/xhtml+xml"))
        ) || (Parser.NamespaceSvg.equals(el.tag().namespace()) && StringUtil.in(el.tagName(), TagSvgHtmlIntegration));
}

private Element createElementFor(Token.StartTag startTag, String namespace) {
    Attributes attributes = startTag.attributes;
    boolean isHtml = NamespaceHtml.equals(namespace);
    if (attributes != null && !attributes.isEmpty()) {
        if (isHtml)
            settings.normalizeAttributes(attributes);
        else if (!settings.preserveAttributeCase())
            ForeignNames.normalizeAttributes(attributes, namespace);
        int dupes = attributes.deduplicate(settings);
        if (dupes > 0)
            error("Dropped duplicate attribute(s) in tag [%s]", startTag.normalName);
        startTag.finaliseAttributeRanges(settings);
    }

    Tag tag = tagFor(startTag.name(), startTag.normalName, namespace, isHtml ? settings : ParseSettings.preserveCase);
    if (isHtml && tag.normalName().equals("form"))
        return new FormElement(tag, null, attributes);
    return new Element(tag, null, attributes);
}

private void doInsertElement(Element el) {
    enforceStackDepthLimit();

    if (formElement != null && isHtmlEl(el, TagFormListed))
        formElement.addElement(el); // connect form controls to their form element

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
        Element el = stack.get(pos);
        if (isHtmlEl(el, "template")) {
            el.appendChild(node); // template contents are stored on the element
            return;
        }
        if (isHtmlEl(el, "table")) {
            Element parent = el.parent();
            if (parent != null)
                el.before(node);
            else
                insertionTarget(stack.get(pos - 1)).appendChild(node);
            return;
        }
    }
    // https://html.spec.whatwg.org/multipage/parsing.html#appropriate-place-for-inserting-a-node
    // fragment case: insert into the first element on the stack (the html element)
    insertionTarget(stack.get(0)).appendChild(node);
}

private void insertAdopted(Node node, Element target) {
    // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
    // 4.15: If lastNode's parent is non-null, then remove lastNode.
    if (node.parent() != null) node.remove();
    // 4.16: Insert lastNode into target before refNode only if pre-insert validity holds.
    if (node.parent() != null || (target != null && target.parent() != null)) return;
    if (target instanceof Document && target.childrenSize() != 0) return;
    for (Node ancestor = target; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) return;
    }
    if (target == null)
        target.appendChild(node);
    else
        target.before(node);
}

private void insertCommentNode(Token.Comment token) {
    insertCommentNode(token, currentElOrDoc());
}

private void insertCommentNode(Token.Comment token, Element target) {
    Node node;
    if (token.isPI()) {
        Token.PI piToken = token.asPI();
        ProcessingInstruction instruction = new ProcessingInstruction(piToken.target(), token.getData());
        NodeInternals.sourceDataStart(instruction, piToken.dataStartPos);
        node = instruction;
    } else {
        node = new Comment(token.getData());
    }
    insertionTarget(target).appendChild(node);
    onNodeInserted(node);
}

private void insertCharacterNode(Token.Character characterToken) {
    insertCharacterNode(characterToken, false);
}

private void insertCharacterNode(Token.Character characterToken, boolean replace) {
    characterToken.normalizeNulls(replace);
    if (characterToken.getData().isEmpty()) return;
    Element target = currentElOrDoc();
    Node node = createCharacterNode(characterToken, insertionTarget(target));
    insertNode(node, target);
    onNodeInserted(node);
}

private Node createCharacterNode(Token.Character characterToken, Element target) {
    final String data = characterToken.getData();

    if (characterToken.isCData())
        return new CDataNode(data);
    else if (target.tag().is(Tag.Data))
        return new DataNode(data);
    else
        return new TextNode(data);
}

private void onNodeInserted(Node node) {
    super.onNodeInserted(node == fragmentRoot && contextElement != null ? contextElement : node);
}