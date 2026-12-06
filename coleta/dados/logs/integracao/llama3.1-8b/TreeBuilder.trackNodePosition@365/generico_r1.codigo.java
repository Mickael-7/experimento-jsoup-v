/**
 * If the parser is tracking source ranges, attach the source range of the token to the node.
 * @param node the node to track
 * @param isStart true if the token is a start tag, false for an end tag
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

    if (isStart)
        NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
    else if (node instanceof Element)
        NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
}

// Internal method to get the current line map
LineMap getLineMap() {
    return lineMap;
}

// Internal method to check if source tracking is enabled
boolean isSourceTrackingEnabled() {
    return trackSourceRange;
}