private boolean process(Token token) {
    if (token.type == Token.TokenType.EOF) {
        return processEOF();
    }
    if (token.type == Token.TokenType.StartTag) {
        return processStartTag(token);
    }
    if (token.type == Token.TokenType.EndTag) {
        return processEndTag(token);
    }
    return false;
}

private boolean processEOF() {
    if (stack.isEmpty()) {
        onNodeClosed(doc); // the root doc is not on the stack, so let this final step close it
        parseComplete = true;
        return true;
    }
    return pop();
}

private boolean processStartTag(Token.StartTag start) {
    final Element element = currentElement();
    if (element == null) {
        return push(element = start.createElement());
    } else if (element.tag().isEmpty()) {
        return push(element = start.createElement());
    } else if (element.tag().isSelfClosing() && start.isSelfClosing()) {
        return true;
    } else if (!element.normalName().equals(start.normalName())) {
        return push(element = start.createElement());
    }
    return true;
}

private boolean processEndTag(Token.EndTag end) {
    final Element element = currentElement();
    if (element == null) {
        return true;
    } else if (!element.normalName().equals(end.normalName())) {
        error("Unexpected end tag: " + end.name());
        return true;
    }
    return pop();
}

private boolean trackNodePosition(Node node, boolean isStart) {
    if (!trackSourceRange) return true;

    if (isStart && node.sourceRange().isTracked())
        return true; // recreated nodes retain the position of their originating token
    if (!isStart && node instanceof Element && ((Element) node).endSourceRange().isTracked())
        return true; // an element's first close is its source close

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
    return true;
}