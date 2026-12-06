private void process(Token t, HtmlTreeBuilder tb) {
    if (this == InRow) {
        return processRow(t, tb);
    } else {
        return processCommon(t, tb);
    }
}

private boolean processCommon(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
            processCharacter(t, tb);
            break;
        case Comment:
            processComment(t, tb);
            break;
        case Doctype:
            tb.error(this);
            return false;
        case StartTag:
            processStartTag(t, tb);
            break;
        case EndTag:
            processEndTag(t, tb);
            break;
        case EOF:
            return tb.process(t, tb.originalState());
        default:
            Validate.wtf("Unexpected state: " + t.type);
    }
    return true;
}

private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
    Token.Character c = t.asCharacter();
    if (StringUtil.isBlank(c.getData())) {
        tb.insertCharacterNode(c);
        return true;
    }
    // Process character data
}

private boolean processComment(Token t, HtmlTreeBuilder tb) {
    tb.insertCommentNode(t.asComment());
    return true;
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    // Process start tag
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    // Process end tag
}

private boolean processRow(Token t, HtmlTreeBuilder tb) {
    // Process row
}

private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
    // Process character data
}

private boolean processComment(Token t, HtmlTreeBuilder tb) {
    tb.insertCommentNode(t.asComment());
    return true;
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    // Process start tag
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    // Process end tag
}

private boolean processRow(Token t, HtmlTreeBuilder tb) {
    // Process row
}