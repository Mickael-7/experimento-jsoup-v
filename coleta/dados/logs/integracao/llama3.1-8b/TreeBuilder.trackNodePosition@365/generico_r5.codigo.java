private void trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return;

    final Token token = currentToken;
    int startPos = token.startPos();
    int endPos = token.endPos();

    if (node instanceof Element) {
        final Element el = (Element) node;
        if (token.isEOF()) {
            startPos = endPos = reader.pos();
        } else if (isStart) { // opening tag
            if (!token.isStartTag() || !el.normalName().equals(token.asStartTag().normalName)) {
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

    NodeInternals.trackNodeSourceRange(node, isStart, lineMap(), startPos, endPos);
}

private static class NodeInternals {
    // ...
    static void trackNodeSourceRange(Node node, boolean isStart, @Nullable LineMap lineMap, int startPos, int endPos) {
        if (isStart) {
            NodeInternals.sourceRange(node, lineMap, startPos, endPos);
        } else if (node instanceof Element) {
            NodeInternals.endSourceRange((Element) node, lineMap, startPos, endPos);
        }
    }
    // ...
}