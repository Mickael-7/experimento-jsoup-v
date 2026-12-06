private boolean processStartTag(String tagName, HtmlTreeBuilder tb) {
    if (isWhitespace(t)) {
        tb.insertCharacterNode(t.asCharacter());
        return true;
    }
    tb.processStartTag(tagName);
    return tb.process(t);
}

private boolean processEndTag(String tagName, HtmlTreeBuilder tb) {
    tb.processEndTag(tagName);
    return tb.process(t);
}

private boolean processCharacters(Token.Character character, HtmlTreeBuilder tb) {
    if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), InTableFoster)) {
        tb.resetPendingTableCharacters();
        tb.markInsertionMode();
        tb.transition(InTableText);
        return tb.process(t);
    }
    tb.insertCharacterNode(character);
    return true;
}

private boolean processCommentNode(Token.Comment comment, HtmlTreeBuilder tb) {
    tb.insertCommentNode(comment);
    return true;
}

private boolean processDoctype(Token.Doctype doctype, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processToken(Token token, HtmlTreeBuilder tb) {
    switch (token.type) {
        case Character:
            return processCharacters(token.asCharacter(), tb);
        case Comment:
            return processCommentNode(token.asComment(), tb);
        case Doctype:
            return processDoctype(token.asDoctype(), tb);
        case StartTag:
            return processStartTag(token.asStartTag().normalName(), tb);
        case EndTag:
            return processEndTag(token.asEndTag().normalName(), tb);
        case EOF:
            // stop parsing
            return true;
        default:
            Validate.wtf("Unexpected state: " + token.type);
    }
    return true;
}

@Override boolean process(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
            processCharacters(t.asCharacter(), tb);
            break;
        case Comment:
            processCommentNode(t.asComment(), tb);
            break;
        case Doctype:
            processDoctype(t.asDoctype(), tb);
            break;
        case StartTag:
            processStartTag(t.asStartTag().normalName(), tb);
            break;
        case EndTag:
            processEndTag(t.asEndTag().normalName(), tb);
            break;
        case EOF:
            // stop parsing
            break;
        default:
            Validate.wtf("Unexpected state: " + t.type);
    }
    return processToken(t, tb);
}