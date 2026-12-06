private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    switch (name) {
        case "a":
            return processTagA(t, tb);
        case "span":
            return processTagSpan(t, tb);
        case "li":
            return processTagLi(t, tb);
        case "html":
            return processHtmlTag(t, tb);
        case "body":
            return processBodyTag(t, tb);
        case "frameset":
            return processFramesetTag(t, tb);
        case "form":
            return processFormTag(t, tb);
        case "plaintext":
            return processPlaintextTag(t, tb);
        case "button":
            return processButtonTag(t, tb);
        case "nobr":
            return processNobrTag(t, tb);
        case "table":
            return processTableTag(t, tb);
        case "input":
            return processInputTag(t, tb);
        case "hr":
            return processHrTag(t, tb);
        case "image":
            return processImageTag(t, tb);
        case "textarea":
            return processTextareaTag(t, tb);
        case "xmp":
            return processXmpTag(t, tb);
        case "iframe":
            return processIframeTag(t, tb);
        case "noembed":
            return processNoembedTag(t, tb);
        case "noscript":
            return processNoscriptTag(t, tb);
        case "select":
            return processSelectTag(t, tb);
        case "math":
            return processMathTag(t, tb);
        case "svg":
            return processSvgTag(t, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processHeadingTag(t, tb);
        case "pre":
        case "listing":
            return processPreTag(t, tb);
        case "dd":
        case "dt":
            return processDdDtTag(t, tb);
        case "option":
            return processOptionTag(t, tb);
        case "optgroup":
            return processOptgroupTag(t, tb);
        case "rb":
        case "rtc":
            return processRubyTag(t, tb);
        case "rp":
        case "rt":
            return processRubyTag(t, tb);
        case "area":
        case "br":
        case "embed":
        case "img":
        case "keygen":
        case "wbr":
            return processEmptyTag(t, tb);
        case "b":
        case "big":
        case "code":
        case "em":
        case "font":
        case "i":
        case "s":
        case "small":
        case "strike":
        case "strong":
        case "tt":
        case "u":
            return processInlineTag(t, tb);
        default:
            return processTag(t, tb);
    }
}

private boolean processTagA(Token t, HtmlTreeBuilder tb) {
    if (tb.getActiveFormattingElement("a") != null) {
        tb.error(this);
        tb.processEndTag("a");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    tb.pushActiveFormattingElements(tb.currentElement());
    return true;
}

private boolean processTagSpan(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processTagLi(Token t, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    ArrayList<Element> stack = tb.getStack();
    for (int i = stack.size() - 1; i > 0; i--) {
        Element el = stack.get(i);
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
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processHtmlTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    if (tb.onStack("template")) return false; // ignore
    // otherwise, merge attributes onto real html (if present)
    ArrayList<Element> stack = tb.getStack();
    if (stack.size() > 0) {
        Element html = tb.getStack().get(0);
        mergeAttributes(t.asStartTag(), html);
    }
    return true;
}

private boolean processBodyTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    ArrayList<Element> stack = tb.getStack();
    if (stack.size() < 2 || !stack.get(1).nameIs("body") || tb.onStack("template")) {
        return false; // ignore
    } else {
        tb.framesetOk(false);
        // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
        Element body = tb.getFromStack("body");
        if (body != null) mergeAttributes(t.asStartTag(), body);
    }
    return true;
}

private boolean processFramesetTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    ArrayList<Element> stack = tb.getStack();
    if (stack.size() < 2 || !stack.get(1).nameIs("body")) {
        return false; // ignore
    } else if (!tb.framesetOk()) {
        return false; // ignore frameset
    } else {
        Element second = stack.get(1);
        if (second.parent() != null)
            second.remove();
        // pop up to html element
        while (stack.size() > 1)
            stack.remove(stack.size() - 1);
        tb.insertElementFor(t.asStartTag());
        tb.transition(InFrameset);
    }
    return true;
}

private boolean processFormTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
        tb.error(this);
        return false;
    }
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertFormElement(t.asStartTag(), true);
    return true;
}

private boolean processPlaintextTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
    return true;
}

private boolean processButtonTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("button")) {
        // close and reprocess
        tb.error(this);
        tb.processEndTag("button");
        tb.process(t.asStartTag());
    } else {
        tb.reconstructFormattingElements();
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
    }
    return true;
}

private boolean processNobrTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    if (tb.inScope("nobr")) {
        tb.error(this);
        tb.processEndTag("nobr");
        tb.reconstructFormattingElements();
    }
    tb.insertElementFor(t.asStartTag());
    tb.pushActiveFormattingElements(tb.currentElement());
    return true;
}

private boolean processTableTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    tb.transition(InTable);
    return true;
}

private boolean processInputTag(Token t, HtmlTreeBuilder tb) {
    if (tb.fragmentContextIs("select")) {
        tb.error(this);
        return false;
    }
    if (tb.inScope("select")) {
        tb.error(this);
        tb.popStackToClose("select");
    }
    tb.reconstructFormattingElements();
    tb.insertEmptyElementFor(t.asStartTag());
    if (!equalsIgnoreAsciiCase(tb.currentElement().attr("type"), "hidden"))
        tb.framesetOk(false);
    return true;
}

private boolean processHrTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags();
        if (tb.inScope("option") || tb.inScope("optgroup"))
            tb.error(this);
    }
    tb.insertEmptyElementFor(t.asStartTag());
    tb.framesetOk(false);
    return true;
}

private boolean processImageTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getFromStack("svg") == null)
        return tb.process(t.asStartTag().name("img")); // change <image> to <img>, unless in svg
    else
        tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processTextareaTag(Token t, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.as