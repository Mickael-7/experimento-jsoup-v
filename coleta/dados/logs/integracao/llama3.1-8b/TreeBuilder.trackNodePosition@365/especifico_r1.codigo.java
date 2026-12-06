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

private int getStartPos(Token token) {
    if (token.isEOF()) {
        return reader.pos();
    }
    return token.startPos();
}

private int getEndPos(Token token) {
    if (token.isEOF()) {
        return reader.pos();
    }
    return token.endPos();
}

private boolean isStartTagMatch(Element element, Token token) {
    return token.isStartTag() && element.normalName().equals(token.asStartTag().normalName);
}

private boolean isEndTagMatch(Element element, Token token) {
    return token.isEndTag() && element.normalName().equals(token.asEndTag().normalName);
}

private boolean isSelfClosingElement(Element element, Token token) {
    return !element.tag().isEmpty() && element.tag().isSelfClosing();
}

void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    final Token token = currentToken;
    int startPos = getStartPos(token);
    int endPos = getEndPos(token);

    // handle implicit element open / closes.
    if (node instanceof Element) {
        final Element el = (Element) node;
        if (token.isEOF()) {
            startPos = endPos = reader.pos();
        } else if (isStart) { // opening tag
            if (!isStartTagMatch(el, token)) {
                endPos = startPos;
            }
        } else { // closing tag
            if (!isSelfClosingElement(el, token) && !isEndTagMatch(el, token)) {
                endPos = startPos;
            }
        }
    }

    if (isStart)
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    else if (node instanceof Element)
        NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
}