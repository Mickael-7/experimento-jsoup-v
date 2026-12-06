private void process(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        processCharacter(t, tb);
    } else if (t.isComment()) {
        processComment(t, tb);
    } else if (t.isDoctype()) {
        processDoctype(t, tb);
    } else if (t.isStartTag()) {
        processStartTag(t, tb);
    } else if (t.isEndTag()) {
        processEndTag(t, tb);
    } else if (t.isEOF()) {
        processEof(t, tb);
    }
}

private void processCharacter(Token.Character character, HtmlTreeBuilder tb) {
    if (StringUtil.isBlank(character.getData())) {
        tb.insertCharacterNode(character);
        return;
    }
    tb.error(this);
    String whitespace = character.getData().replaceAll("[^\\t\\n\\f\\r ]", "");
    if (!whitespace.isEmpty()) {
        character.data(whitespace);
        tb.insertCharacterNode(character);
    }
}

private void processComment(Token.Comment comment, HtmlTreeBuilder tb) {
    tb.insertCommentNode(comment);
}

private void processDoctype(Token.Doctype doctype, HtmlTreeBuilder tb) {
    tb.error(this);
}

private void processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    String namespace = tb.currentElNs();
    if (tb.isParsingTemplateContents()) {
        tb.insertForeignElementFor(startTag, namespace);
    } else {
        tb.insertElementFor(startTag);
    }
    if (startTag.normalName().equals("font") && (
        startTag.hasAttributeIgnoreCase("color")
            || startTag.hasAttributeIgnoreCase("face")
            || startTag.hasAttributeIgnoreCase("size"))) {
        tb.transition(ForeignContent);
    }
}

private void processEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    if (endTag.normalName().equals("br") || endTag.normalName().equals("p")) {
        tb.transition(ForeignContent);
        return;
    }
    if (endTag.normalName().equals("script") && tb.currentElementIs("script", Parser.NamespaceSvg)) {
        tb.pop();
        return;
    }
    ArrayList<Element> stack = tb.getStack();
    if (stack.isEmpty()) {
        tb.error(this);
        return;
    }
    int i = stack.size() - 1;
    Element el = stack.get(i);
    if (!el.nameIs(endTag.normalName)) {
        tb.error(this);
        return;
    }
    while (i != 0) {
        if (el.nameIs(endTag.normalName)) {
            tb.popStackToCloseAnyNamespace(el.normalName());
            return;
        }
        i--;
        el = stack.get(i);
        if (isHtmlEl(el)) {
            tb.transition(ForeignContent);
            return;
        }
    }
}

private void processEof(Token.Eof eof, HtmlTreeBuilder tb) {
    // do nothing
}