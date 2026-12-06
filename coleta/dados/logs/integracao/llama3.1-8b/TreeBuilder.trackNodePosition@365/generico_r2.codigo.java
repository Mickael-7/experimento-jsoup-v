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

    if (isStart) {
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
        if (nodeListener != null) {
            nodeListener.head(node, stack.size());
        }
    } else {
        NodeInternals.endSourceRange(node, lineMap(), startPos, endPos);
        if (nodeListener != null) {
            nodeListener.tail(node, stack.size());
        }
    }
}

void onNodeAdded(Node node, int stackSize) {
    if (nodeListener != null) {
        nodeListener.head(node, stackSize);
    }
}

void onNodeRemoved(Node node, int stackSize) {
    if (nodeListener != null) {
        nodeListener.tail(node, stackSize);
    }
}