private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isEOF()) {
        tb.error(this);
        // if current node is script: already started
        tb.pop();
        tb.transition(tb.originalState());
        if (tb.state() == Text) // stack is such that we couldn't transition out; just close
            tb.transition(InBody);
        return tb.process(t);
    } else if (t.isEndTag()) {
        // if: An end tag whose tag name is "script" -- scripting nesting level, if evaluating scripts
        tb.pop();
        tb.transition(tb.originalState());
    }
    return true;
}

private boolean endTagTokenProcess(Token t, HtmlTreeBuilder tb) {
    tb.pop();
    tb.transition(tb.originalState());
    return true;
}

private boolean eofTokenProcess(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.pop();
    tb.transition(tb.originalState());
    if (tb.state() == Text) // stack is such that we couldn't transition out; just close
        tb.transition(InBody);
    return tb.process(t);
}

private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        tb.insertCharacterNode(t.asCharacter());
    } else if (t.isEOF()) {
        eofTokenProcess(t, tb);
    } else if (t.isEndTag()) {
        endTagTokenProcess(t, tb);
    }
    return true;
}