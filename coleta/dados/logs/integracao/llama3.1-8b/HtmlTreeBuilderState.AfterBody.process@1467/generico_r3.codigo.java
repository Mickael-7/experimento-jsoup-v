private boolean process(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
            return processCharacter(t, tb);
        case Comment:
            return processComment(t, tb);
        case Doctype:
            return processDoctype(t, tb);
        case StartTag:
            return processStartTag(t, tb);
        case EndTag:
            return processEndTag(t, tb);
        case EOF:
            return processEof(t, tb);
        default:
            Validate.wtf("Unexpected state: " + t.type);
    }
}

private boolean processCharacter(Token.Character t, HtmlTreeBuilder tb) {
    // Implementação para caracteres
    tb.insertCharacterNode(t);
    return true;
}

private boolean processComment(Token.Comment t, HtmlTreeBuilder tb) {
    // Implementação para comentários
    tb.insertCommentNode(t);
    return true;
}

private boolean processDoctype(Token.Doctype t, HtmlTreeBuilder tb) {
    // Implementação para documento de tipo
    tb.error(this);
    return false;
}

private boolean processStartTag(Token.StartTag t, HtmlTreeBuilder tb) {
    // Implementação para tags de início
    tb.insertElementFor(t);
    return true;
}

private boolean processEndTag(Token.EndTag t, HtmlTreeBuilder tb) {
    // Implementação para tags de fim
    tb.pop();
    return true;
}

private boolean processEof(Token.EOF t, HtmlTreeBuilder tb) {
    // Implementação para EOF
    return true;
}