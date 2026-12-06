void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    final Token token = currentToken;
    int startPos = token.startPos();
    int endPos = token.endPos();

    // handle implicit element open / closes.
    if (node instanceof Element) {
        final Element el = (Element) node;
        if (token.isEOF()) {
            startPos = endPos = reader.pos();
        } else if (isStart) { // opening tag
            if  (!token.isStartTag() || !el.normalName().equals(token.asStartTag().normalName)) {
                endPos = startPos;
            }
        } else { // closing tag
            if (!el.tag().isEmpty() && !el.tag().isSelfClosing()) {
                if (!token.isEndTag() || !el.normalName().equals(token.asEndTag().normalName)) {
                    endPos = startPos;
                }
            }
        }
    }

    if (isStart)
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    else if (node instanceof Element)
        NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
}

// Novo método para calcular a posição do token.
private int calculateTokenPosition(Token token) {
    if (token.isEOF()) {
        return reader.pos();
    } else {
        return token.startPos();
    }
}

// Novo método para calcular a posição do token ao fechar a tag.
private int calculateTokenPosition(Token token, Element element) {
    if (token.isEOF()) {
        return reader.pos();
    } else if (token.isStartTag() && !element.normalName().equals(token.asStartTag().normalName)) {
        return token.startPos();
    } else if (token.isEndTag() && !element.normalName().equals(token.asEndTag().normalName)) {
        return token.startPos();
    } else {
        return token.endPos();
    }
}

// Refatorado do método trackNodePosition
void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    final Token token = currentToken;
    int startPos = calculateTokenPosition(token);
    int endPos = calculateTokenPosition(token, node instanceof Element ? (Element) node : null);

    if (isStart)
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    else if (node instanceof Element)
        NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
}