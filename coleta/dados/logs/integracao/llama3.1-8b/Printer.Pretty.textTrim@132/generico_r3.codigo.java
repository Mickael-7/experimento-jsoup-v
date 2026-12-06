// Criamos um método para verificar se um elemento é um bloco
private boolean isBlockElement(Element element) {
    return element.isBlock() || element.tag().preserveWhitespace();
}

// Criamos um método para verificar se um texto é em branco
private boolean isBlankText(TextNode textNode) {
    return textNode.isBlank();
}

// Criamos um método para calcular a opção de trim do texto
int calculateTrimOptions(TextNode node) {
    // Se o elemento pai não é um bloco, não trim o texto
    if (!isBlockElement(node.parentNode())) return Entities.ForText;

    // Se o texto anterior não é um texto em branco, trim o texto
    if (node.previousSibling() != null && !(node.previousSibling() instanceof TextNode)) {
        return Entities.TrimLeading;
    }

    // Se o texto seguinte não é um texto em branco e tem espaço em branco no início, trim o texto
    TextNode nextTextNode = getNextNonBlankTextNode(node);
    if (nextTextNode != null && nextTextNode.nodeValue().codePointAt(0) == '\u0020') {
        return Entities.TrimTrailing;
    }

    return Entities.ForText;
}

// Criamos um método para obter o texto não vazio seguinte
@Nullable
TextNode getNextNonBlankTextNode(TextNode node) {
    while (node != null && isBlankText(node)) {
        node = node.nextSibling();
    }
    return node;
}

// Refatoramos o método textTrim para usar os métodos criados acima
int textTrim(TextNode node, int options) {
    return calculateTrimOptions(node) | options;
}