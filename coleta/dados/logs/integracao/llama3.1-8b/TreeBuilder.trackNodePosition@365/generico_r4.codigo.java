void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    Token token = currentToken;
    int startPos = token.startPos();
    int endPos = token.endPos();

    // handle implicit element open / closes.
    if (node instanceof Element) {
        Element el = (Element) node;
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

void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    LineMap lineMap = lineMap();
    Token token = currentToken;
    int startPos = token.startPos();
    int endPos = token.endPos();

    // handle implicit element open / closes.
    if (node instanceof Element) {
        Element el = (Element) node;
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
        NodeInternals.sourceRange(node, lineMap, startPos, endPos);
    else if (node instanceof Element)
        NodeInternals.endSourceRange((Element) node, lineMap, startPos, endPos);
}

void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    if (isStart && node.sourceRange().isTracked())
        return; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return; // an element's first close is its source close

    int startPos, endPos;
    if (node instanceof Element) {
        Element el = (Element) node;
        if (currentToken.isEOF()) {
            startPos = endPos = reader.pos();
        } else {
            startPos = currentToken.startPos();
            endPos = currentToken.endPos();

            if (isStart) {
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
    } else {
        startPos = currentToken.startPos();
        endPos = currentToken.endPos();
    }

    if (isStart)
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    else if (node instanceof Element)
        NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
}