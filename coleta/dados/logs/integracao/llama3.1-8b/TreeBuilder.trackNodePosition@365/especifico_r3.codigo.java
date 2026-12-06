/**
 * Tracks the position of the given Node in the document. If tracking source ranges, then the source range is
 * optionally updated, depending on whether this is the start of the node, or its end.
 * @param node the Node to track
 * @param isStart true if this is the start of the node, false if it is the end
 */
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

    trackNodePositionImpl(node, lineMap(), startPos, endPos);
}

private void trackNodePositionImpl(Node node, LineMap lineMap, int startPos, int endPos) {
    if (isStartNode(node)) {
        NodeInternals.sourceRange(node, lineMap, startPos, endPos);
    } else if (node instanceof Element) {
        NodeInternals.endSourceRange((Element) node, lineMap, startPos, endPos);
    }
}

private boolean isStartNode(Node node) {
    return node instanceof Element && ((Element) node).tag().isEmpty() && !((Element) node).tag().isSelfClosing();
}

void onNodeInserted(Node node) {
    trackNodePosition(node, true);

    if (nodeListener != null)
        nodeListener.head(node, stack.size());
}

void onNodeClosed(Node node) {
    trackNodePosition(node, false);

    if (nodeListener != null)
        nodeListener.tail(node, stack.size());
}

private void trackNodePosition(Node node, boolean isStart) {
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

    trackNodePositionImpl(node, lineMap(), startPos, endPos);
}

private void trackNodePositionImpl(Node node, LineMap lineMap, int startPos, int endPos) {
    if (isStartNode(node)) {
        NodeInternals.sourceRange(node, lineMap, startPos, endPos);
    } else if (node instanceof Element) {
        NodeInternals.endSourceRange((Element) node, lineMap, startPos, endPos);
    }
}

private boolean isStartNode(Node node) {
    return node instanceof Element && ((Element) node).tag().isEmpty() && !((Element) node).tag().isSelfClosing();
}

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

    trackNodePositionImpl(node, lineMap(), startPos, endPos);
}

private void trackNodePositionImpl(Node node, LineMap lineMap, int startPos, int endPos) {
    if (isStartNode(node)) {
        NodeInternals.sourceRange(node, lineMap, startPos, endPos);
    } else if (node instanceof Element) {
        NodeInternals.endSourceRange((Element) node, lineMap, startPos, endPos);
    }
}

private boolean isStartNode(Node node) {
    return node instanceof Element && ((Element) node).tag().isEmpty() && !((Element) node).tag().isSelfClosing();
}

void onNodeInserted(Node node) {
    trackNodePosition(node, true);

    if (nodeListener != null)
        nodeListener.head(node, stack.size());
}

void onNodeClosed(Node node) {
    trackNodePosition(node, false);

    if (nodeListener != null)
        nodeListener.tail(node, stack.size());
}