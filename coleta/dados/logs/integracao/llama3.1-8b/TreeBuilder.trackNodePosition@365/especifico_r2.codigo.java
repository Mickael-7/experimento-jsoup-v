void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    int startPos = currentToken.startPos();
    int endPos = currentToken.endPos();

    // handle implicit element open / closes.
    if (node instanceof Element) {
        final Element el = (Element) node;
        if (currentToken.isEOF()) {
            startPos = endPos = reader.pos();
        } else if (isStart) { // opening tag
            if  (!currentToken.isStartTag() || !el.normalName().equals(currentToken.asStartTag().normalName)) {
                endPos = startPos;
            }
        } else { // closing tag
            if (!el.tag().isEmpty() && !el.tag().isSelfClosing()) {
                if (!currentToken.isEndTag() || !el.normalName().equals(currentToken.asEndTag().normalName)) {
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

int startPos() {
    return currentToken.startPos();
}

int endPos() {
    return currentToken.endPos();
}

boolean isStartTagMatching(Element el) {
    return currentToken.isStartTag() && el.normalName().equals(currentToken.asStartTag().normalName);
}

boolean isEndTagMatching(Element el) {
    return currentToken.isEndTag() && el.normalName().equals(currentToken.asEndTag().normalName);
}

void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    int startPos = startPos();
    int endPos = endPos();

    // handle implicit element open / closes.
    if (node instanceof Element) {
        final Element el = (Element) node;
        if (currentToken.isEOF()) {
            startPos = endPos = reader.pos();
        } else {
            if (isStart && !isStartTagMatching(el)) {
                endPos = startPos;
            } else if (!isStart && !isEndTagMatching(el)) {
                endPos = startPos;
            }
        }
    }

    if (isStart)
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    else if (node instanceof Element)
        NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
}