private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isWhitespace()) {
        return insertWhitespace(tb, t);
    } else if (t.isComment()) {
        return insertComment(tb, t);
    } else if (t.isDoctype()) {
        return processDoctype(t, tb);
    } else if (t.isStartTag()) {
        return processStartTag(t, tb);
    } else if (t.isEndTag()) {
        return processEndTag(t, tb);
    } else if (t.isEOF()) {
        return processEof(t, tb);
    } else {
        tb.error(this);
        return false;
    }
}

private boolean insertWhitespace(HtmlTreeBuilder tb, Token t) {
    tb.insertCharacterNode(t.asCharacter());
    return true;
}

private boolean insertComment(HtmlTreeBuilder tb, Token t) {
    tb.insertCommentNode(t.asComment());
    return true;
}

private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
    if (tb.settings.preserveTagCase()) {
        tb.getDocument().appendChild(new DocumentType(t.asDoctype().getName(), t.asDoctype().getPublicIdentifier(), t.asDoctype().getSystemIdentifier()));
    } else {
        DocumentType doctype = new DocumentType(asciiLowerCase(t.asDoctype().getName()), t.asDoctype().getPublicIdentifier(), t.asDoctype().getSystemIdentifier());
        doctype.setPubSysKey(t.asDoctype().getPubSysKey());
        tb.getDocument().appendChild(doctype);
    }
    tb.getDocument().quirksMode(Document.QuirksMode.quirks);
    tb.transition(BeforeHtml);
    return true;
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    if (t.asStartTag().normalName().equals("html")) {
        tb.transition(BeforeHtml);
        return true;
    } else if (t.asStartTag().normalName().equals("body")) {
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
        tb.transition(InBody);
        return true;
    } else if (t.asStartTag().normalName().equals("frameset")) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(InFrameset);
        return true;
    } else if (inSorted(t.asStartTag().normalName(), BeforeHtmlToHead)) {
        return anythingElse(t, tb);
    } else if (t.asStartTag().normalName().equals("head")) {
        Element head = tb.insertElementFor(t.asStartTag());
        tb.setHeadElement(head);
        tb.transition(InHead);
        return true;
    } else {
        return anythingElse(t, tb);
    }
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    if (t.asEndTag().normalName().equals("body")) {
        tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
        tb.transition(AfterBody);
        return true;
    } else if (t.asEndTag().normalName().equals("html")) {
        tb.transition(AfterBody);
        return tb.process(t);
    } else if (t.asEndTag().normalName().equals("template")) {
        tb.process(t, InHead);
        return true;
    } else if (inSorted(t.asEndTag().normalName(), AfterHeadBody)) {
        return anythingElse(t, tb);
    } else if (inSorted(t.asEndTag().normalName(), Constants.InHeadEnd)) {
        return anythingElse(t, tb);
    } else {
        return anythingElse(t, tb);
    }
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processEof(Token t, HtmlTreeBuilder tb) {
    if (tb.templateModeSize() > 0) {
        return tb.process(t, InTemplate);
    } else if (tb.onStackNot(Constants.InBodyEndOtherErrors)) {
        tb.error(this);
    }
    return true;
}

private boolean insertWhitespace(HtmlTreeBuilder tb, Token t) {
    tb.insertCharacterNode(t.asCharacter());
    return true;
}

private boolean insertComment(HtmlTreeBuilder tb, Token t) {
    tb.insertCommentNode(t.asComment());
    return true;
}

private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
    if (tb.settings.preserveTagCase()) {
        tb.getDocument().appendChild(new DocumentType(t.asDoctype().getName(), t.asDoctype().getPublicIdentifier(), t.asDoctype().getSystemIdentifier()));
    } else {
        DocumentType doctype = new DocumentType(asciiLowerCase(t.asDoctype().getName()), t.asDoctype().getPublicIdentifier(), t.asDoctype().getSystemIdentifier());
        doctype.setPubSysKey(t.asDoctype().getPubSysKey());
        tb.getDocument().appendChild(doctype);
    }
    tb.getDocument().quirksMode(Document.QuirksMode.quirks);
    tb.transition(BeforeHtml);
    return true;
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    if (t.asStartTag().normalName().equals("html")) {
        tb.transition(BeforeHtml);
        return true;
    } else if (t.asStartTag().normalName().equals("body")) {
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
        tb.transition(InBody);
        return true;
    } else if (t.asStartTag().normalName().equals("frameset")) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(InFrameset);
        return true;
    } else if (inSorted(t.asStartTag().normalName(), BeforeHtmlToHead)) {
        return anythingElse(t, tb);
    } else if (t.asStartTag().normalName().equals("head")) {
        Element head = tb.insertElementFor(t.asStartTag());
        tb.setHeadElement(head);
        tb.transition(InHead);
        return true;
    } else {
        return anythingElse(t, tb);
    }
}

private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    if (t.asEndTag().normalName().equals("body")) {
        tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
        tb.transition(AfterBody);
        return true;
    } else if (t.asEndTag().normalName().equals("html")) {
        tb.transition(AfterBody);
        return tb.process(t);
    } else if (t.asEndTag().normalName().equals("template")) {
        tb.process(t, InHead);
        return true;
    } else if (inSorted(t.asEndTag().normalName(), AfterHeadBody)) {
        return anythingElse(t, tb);
    } else if (inSorted(t.asEndTag().normalName(), Constants.InHeadEnd)) {
        return anythingElse(t, tb);
    } else {
        return anythingElse(t, tb);
    }
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processEof(Token t, HtmlTreeBuilder tb) {
    if (tb.templateModeSize() > 0) {
        return tb.process(t, InTemplate);
    } else if (tb.onStackNot(Constants.InBodyEndOtherErrors)) {
        tb.error(this);
    }
    return true;
}

private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    switch (name) {
        case "a":
            if (tb.getActiveFormattingElement("a") != null) {
                tb.error(this);
                tb.processEndTag("a");

                // still on stack?
                Element remainingA = tb.getFromStack("a");
                if (remainingA != null) {
                    tb.removeFromActiveFormattingElements(remainingA);
                    tb.removeFromStack(remainingA);
                }
            }
            tb.reconstructFormattingElements();
            el = tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(el);
            break;
        case "span":
            // same as final else, but short circuits lots of checks
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            break;
        case "li":
            tb.framesetOk(false);
            stack = tb.getStack();
            for (int i = stack.size() - 1; i > 0; i--) {
                el = stack.get(i);
                if (el.nameIs("li")) {
                    tb.processEndTag("li");
                    break;
                }
                if (isSpecial(el) && !inSorted(el.normalName(), Constants.InBodyStartLiBreakers))
                    break;
            }
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            break;
        case "html":
            tb.error(this);
            if (tb.onStack("template")) return false; // ignore
            // otherwise, merge attributes onto real html (if present)
            stack = tb.getStack();
            if (stack.size() > 0) {
                Element html = tb.getStack().get(0);
                mergeAttributes(startTag, html);
            }
            break;
        case "body":
            tb.error(this);
            stack =