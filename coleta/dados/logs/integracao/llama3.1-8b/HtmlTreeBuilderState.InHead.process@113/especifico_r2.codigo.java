private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    return processToken(startTag, tb, this);
}

private boolean processEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    return processToken(endTag, tb, this);
}

private boolean processToken(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    if (t.isCharacter()) {
        return processCharacter(t, tb, state);
    } else if (t.isComment()) {
        return processComment(t, tb, state);
    } else if (t.isDoctype()) {
        return processDoctype(t, tb, state);
    } else if (t.isStartTag()) {
        return processStartTag(t, tb, state);
    } else if (t.isEndTag()) {
        return processEndTag(t, tb, state);
    } else if (t.isEOF()) {
        return processEOF(t, tb, state);
    } else {
        return false;
    }
}

private boolean processCharacter(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    if (isWhitespace(character)) {
        tb.insertCharacterNode(character);
    } else {
        tb.error(state);
        String whitespace = character.getData().replaceAll("[^\\t\\n\\f\\r ]", "");
        if (!whitespace.isEmpty()) {
            character.data(whitespace);
            tb.insertCharacterNode(character);
        }
    }
    return true;
}

private boolean processComment(Token.Comment comment, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.insertCommentNode(comment);
    return true;
}

private boolean processDoctype(Token.Doctype doctype, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.error(state);
    return false;
}

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    if (isHtmlEl(startTag)) {
        return processHtmlStartTag(startTag, tb, state);
    } else if (HtmlTreeBuilder.isMathmlTextIntegration(startTag)) {
        return processMathmlStartTag(startTag, tb, state);
    } else if (HtmlTreeBuilder.isHtmlIntegration(startTag)) {
        return processHtmlIntegrationStartTag(startTag, tb, state);
    } else {
        return processForeignStartTag(startTag, tb, state);
    }
}

private boolean processHtmlStartTag(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.insertElementFor(startTag);
    return true;
}

private boolean processMathmlStartTag(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
    return true;
}

private boolean processHtmlIntegrationStartTag(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.insertForeignElementFor(startTag, Parser.NamespaceHtml);
    return true;
}

private boolean processForeignStartTag(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.insertForeignElementFor(startTag, tb.currentElNs());
    return true;
}

private boolean processEndTag(Token.EndTag endTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    if (endTag.normalName.equals("br") || endTag.normalName.equals("p")) {
        return breakoutToHtml(endTag, tb, state);
    } else if (endTag.normalName.equals("script") && tb.currentElementIs("script", Parser.NamespaceSvg)) {
        return processScriptEndTag(endTag, tb, state);
    } else {
        return processHtmlEndTag(endTag, tb, state);
    }
}

private boolean processHtmlEndTag(Token.EndTag endTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.popStackToCloseAnyNamespace(endTag.normalName());
    return true;
}

private boolean processScriptEndTag(Token.EndTag endTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.pop();
    return true;
}

private boolean breakoutToHtml(Token.EndTag endTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    while (!tb.getStack().isEmpty()) {
        Element current = tb.currentElement();
        if (isHtmlEl(current) || HtmlTreeBuilder.isMathmlTextIntegration(current) || HtmlTreeBuilder.isHtmlIntegration(current)) {
            break;
        }
        tb.pop();
    }
    return processHtmlEndTag(endTag, tb, state);
}

private boolean processEOF(Token.EOF eof, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    return true;
}

@Override
boolean process(Token t, HtmlTreeBuilder tb) {
    return processToken(t, tb, this);
}