    void trackNodePosition(Node node, boolean isStart) {
        if (!trackSourceRange) return;

        if (isStart && node.sourceRange().isTracked()) {
            return; // recreated nodes retain the position of their originating token
        }

        final Token token = currentToken;
        int startPos = token.startPos();
        int endPos = token.endPos();

        if (node instanceof Element) {
            Element el = (Element) node;
            if (token.isEOF()) {
                startPos = endPos = reader.pos();
            } else if (isStart) {
                if (!token.isStartTag() || !el.normalName().equals(token.asStartTag().normalName)) {
                    endPos = startPos;
                }
            } else {
                if (!el.tag().isEmpty() && !el.tag().isSelfClosing()) {
                    if (!token.isEndTag() || !el.normalName().equals(token.asEndTag().normalName)) {
                        endPos = startPos;
                    }
                }
            }
        }

        if (isStart) {
            NodeInternals.sourceRange(node, lineMap(), startPos, endPos);
        } else if (node instanceof Element) {
            NodeInternals.endSourceRange((Element) node, lineMap(), startPos, endPos);
        }
    }