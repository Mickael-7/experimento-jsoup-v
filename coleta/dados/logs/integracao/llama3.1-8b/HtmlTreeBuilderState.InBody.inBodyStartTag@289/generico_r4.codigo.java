private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    // Extracted into a separate method for clarity
    switch (name) {
        case "a":
            return processAStartTag(t, tb);
        case "span":
            return processSpanStartTag(t, tb);
        case "li":
            return processLIStartTag(t, tb);
        case "html":
            return processHTMLStartTag(t, tb);
        case "body":
            return processBodyStartTag(t, tb);
        case "frameset":
            return processFramesetStartTag(t, tb);
        case "form":
            return processFormStartTag(t, tb);
        case "plaintext":
            return processPlaintextStartTag(t, tb);
        case "button":
            return processButtonStartTag(t, tb);
        case "nobr":
            return processNobrStartTag(t, tb);
        case "table":
            return processTableStartTag(t, tb);
        case "input":
            return processInputStartTag(t, tb);
        case "hr":
            return processHRStartTag(t, tb);
        case "image":
            return processImageStartTag(t, tb);
        case "textarea":
            return processTextareaStartTag(t, tb);
        case "xmp":
            return processXmpStartTag(t, tb);
        case "iframe":
            return processIFrameStartTag(t, tb);
        case "noembed":
            return processNoembedStartTag(t, tb);
        case "noscript":
            return processNoscriptStartTag(t, tb);
        case "select":
            return processSelectStartTag(t, tb);
        case "math":
            return processMathStartTag(t, tb);
        case "svg":
            return processSvgStartTag(t, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processHeadingStartTag(t, tb);
        case "pre":
        case "listing":
            return processPreStartTag(t, tb);
        case "dd":
        case "dt":
            return processDDStartTag(t, tb);
        case "option":
            return processOptionStartTag(t, tb);
        case "optgroup":
            return processOptgroupStartTag(t, tb);
        case "rb":
        case "rtc":
            return processRubyStartTag(t, tb);
        case "rp":
        case "rt":
            return processRubyStartTag(t, tb);
        case "area":
        case "br":
        case "embed":
        case "keygen":
        case "wbr":
            return processEmptyStartTag(t, tb);
        default:
            return processDefaultStartTag(t, tb);
    }
}

// Extracted methods for clarity
private boolean processAStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getActiveFormattingElement("a") != null) {
        tb.error(this);
        tb.processEndTag("a");
        tb.removeFromActiveFormattingElements(tb.getActiveFormattingElement("a"));
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    tb.pushActiveFormattingElements(tb.getActiveElement());
    return true;
}

private boolean processSpanStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processLIStartTag(Token t, HtmlTreeBuilder tb) {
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
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processHTMLStartTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    if (tb.onStack("template")) return false; // ignore
    // otherwise, merge attributes onto real html (if present)
    stack = tb.getStack();
    if (stack.size() > 0) {
        Element html = tb.getStack().get(0);
        mergeAttributes(t.asStartTag(), html);
    }
    return true;
}

private boolean processBodyStartTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    stack = tb.getStack();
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

private boolean processFramesetStartTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    stack = tb.getStack();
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

private boolean processFormStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
        tb.error(this);
        return false;
    }
    if (tb.inButtonScope("p")) {
        tb.closeElement("p");
    }
    tb.insertFormElement(t.asStartTag(), true);
    return true;
}

private boolean processPlaintextStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
    return true;
}

private boolean processButtonStartTag(Token t, HtmlTreeBuilder tb) {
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

private boolean processNobrStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    if (tb.inScope("nobr")) {
        tb.error(this);
        tb.processEndTag("nobr");
        tb.reconstructFormattingElements();
    }
    tb.insertElementFor(t.asStartTag());
    tb.pushActiveFormattingElements(tb.getActiveElement());
    return true;
}

private boolean processTableStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    tb.transition(InTable);
    return true;
}

private boolean processInputStartTag(Token t, HtmlTreeBuilder tb) {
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
    if (!equalsIgnoreAsciiCase(tb.getActiveElement().attr("type"), "hidden"))
        tb.framesetOk(false);
    return true;
}

private boolean processHRStartTag(Token t, HtmlTreeBuilder tb) {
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

private boolean processImageStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getFromStack("svg") == null)
        return tb.process(t.asStartTag().name("img")); // change <image> to <img>, unless in svg
    else
        tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processTextareaStartTag(Token t, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processXmpStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.reconstructFormattingElements();
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processIFrameStartTag(Token t, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processNoembedStartTag(Token t, HtmlTreeBuilder tb) {
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processNoscriptStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.startNoscript(t.asStartTag());
    return true;
}

private boolean processSelectStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.fragmentContextIs("select")) {
        tb.error(this);
        return false;
    }
    if (tb.inScope("select")) {
        tb.error(this);
        tb.popStackToClose("select");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    return true;
}

private boolean processMathStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(t.asStartTag(), Parser.NamespaceMathml);
    return true;
}

private boolean processSvgStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(t.asStartTag(), Parser.NamespaceSvg);
    return true;
}

private boolean processHeadingStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
        tb.error(this);
        tb.pop();
    }
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processPreStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    return true;
}

private boolean processDDStartTag(Token t, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    stack = tb.getStack();
    final int bottom = stack.size() - 1;
    final int upper = bottom >= MaxStackScan ? bottom - MaxStackScan : 0;
    for (int i = bottom; i >= upper; i--) {
        el = stack.get(i);
        if (inSorted(el.normalName(), Constants.DdDt)) {
            tb.processEndTag(el.normalName());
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

private boolean processOptionStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags("optgroup");
        if (tb.inScope("option"))
            tb.error(this);
    } else if (tb.currentElementIs("option")) {
        tb.processEndTag("option");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processOptgroupStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags();
        if (tb.inScope("option") || tb.inScope("optgroup"))
            tb.error(this);
    } else if (tb.currentElementIs("option")) {
        tb.processEndTag("option");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processRubyStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("ruby")) {
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs("ruby"))
            tb.error(this);
    }
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processEmptyStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertEmptyElementFor(t.asStartTag());
    tb.framesetOk(false);
    return true;
}

private boolean processDefaultStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    return true;
}