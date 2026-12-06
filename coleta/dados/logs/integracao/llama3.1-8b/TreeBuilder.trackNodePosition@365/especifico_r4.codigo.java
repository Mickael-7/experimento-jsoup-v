private void trackStartNodePosition(Node node, int startPos) {
    if (!trackSourceRange) return;

    NodeInternals.sourceRange(node, lineMap(), startPos, currentToken.endPos());
}

private void trackEndNodePosition(Node node, int startPos, int endPos) {
    if (!trackSourceRange) return;

    NodeInternals.endSourceRange(node, lineMap(), startPos, endPos);
}

private void trackImplicitNodePosition(Node node, int startPos, int endPos) {
    if (!trackSourceRange) return;

    if (node instanceof Element) {
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    }
}

private void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    final Token token = currentToken;
    int startPos = token.startPos();
    int endPos = token.endPos();

    if (isStart) {
        if (token.isEOF()) {
            startPos = endPos = reader.pos();
        } else if (node instanceof Element) {
            final Element el = (Element) node;
            if (!token.isStartTag() || !el.normalName().equals(token.asStartTag().normalName)) {
                endPos = startPos;
            }
        }
        trackStartNodePosition(node, startPos);
    } else if (node instanceof Element) {
        final Element el = (Element) node;
        if (!el.tag().isEmpty() && !el.tag().isSelfClosing()) {
            if (!token.isEndTag() || !el.normalName().equals(token.asEndTag().normalName)) {
                endPos = startPos;
            }
        }
        trackEndNodePosition(node, startPos, endPos);
    } else {
        trackImplicitNodePosition(node, startPos, endPos);
    }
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