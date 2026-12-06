private boolean process(Token t, HtmlTreeBuilder tb) {
    HtmlTreeBuilderState currentState = tb.state();
    return currentState.process(t, tb);
}

public abstract class HtmlTreeBuilderState {
    // ...
    public abstract boolean process(Token t, HtmlTreeBuilder tb);
}

protected boolean processWhitespace(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        String data = t.asCharacter().getData();
        if (StringUtil.isBlank(data)) {
            tb.insertCharacterNode(t.asCharacter());
            return true;
        }
    }
    return false;
}

protected boolean processComment(Token t, HtmlTreeBuilder tb) {
    if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    }
    return false;
}

// ...