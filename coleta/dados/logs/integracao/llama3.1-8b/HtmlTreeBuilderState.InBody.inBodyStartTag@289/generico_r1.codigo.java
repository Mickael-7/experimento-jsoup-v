private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    switch (name) {
        case "a":
            return processA(startTag, tb);
        case "span":
            return processSpan(startTag, tb);
        case "li":
            return processLi(startTag, tb);
        case "html":
            return processHtml(startTag, tb);
        case "body":
            return processBody(startTag, tb);
        case "frameset":
            return processFrameset(startTag, tb);
        case "form":
            return processForm(startTag, tb);
        case "plaintext":
            return processPlaintext(startTag, tb);
        case "button":
            return processButton(startTag, tb);
        case "nobr":
            return processNobr(startTag, tb);
        case "table":
            return processTable(startTag, tb);
        case "input":
            return processInput(startTag, tb);
        case "hr":
            return processHr(startTag, tb);
        case "image":
            return processImage(startTag, tb);
        case "textarea":
            return processTextarea(startTag, tb);
        case "xmp":
            return processXmp(startTag, tb);
        case "iframe":
            return processIframe(startTag, tb);
        case "noembed":
            return processNoembed(startTag, tb);
        case "noscript":
            return processNoscript(startTag, tb);
        case "select":
            return processSelect(startTag, tb);
        case "math":
            return processMath(startTag, tb);
        case "svg":
            return processSvg(startTag, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processHeadings(startTag, tb);
        case "pre":
        case "listing":
            return processPre(startTag, tb);
        case "dd":
        case "dt":
            return processDdDt(startTag, tb);
        case "option":
            return processOption(startTag, tb);
        case "optgroup":
            return processOptgroup(startTag, tb);
        case "rb":
        case "rtc":
            return processRuby(startTag, tb);
        case "rp":
        case "rt":
            return processRuby(startTag, tb);
        case "area":
        case "br":
        case "embed":
        case "keygen":
        case "wbr":
            return processEmptyElements(startTag, tb);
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
            return processFormattingElements(startTag, tb);
        default:
            return processDefault(startTag, tb);
    }
}

private boolean processA(Token.StartTag startTag, HtmlTreeBuilder tb) {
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
    return true;
}

private boolean processSpan(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    return true;
}

private boolean processLi(Token.StartTag startTag, HtmlTreeBuilder tb) {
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
    return true;
}

private boolean processHtml(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    if (tb.onStack("template")) return false; // ignore
    // otherwise, merge attributes onto real html (if present)
    stack = tb.getStack();
    if (stack.size() > 0) {
        Element html = tb.getStack().get(0);
        mergeAttributes(startTag, html);
    }
    return true;
}

private boolean processBody(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    stack = tb.getStack();
    if (stack.size() < 2 || !stack.get(1).nameIs("body") || tb.onStack("template")) {
        return false; // ignore
    } else {
        tb.framesetOk(false);
        // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
        Element body = tb.getFromStack("body");
        if (body != null) mergeAttributes(startTag, body);
    }
    return true;
}

private boolean processFrameset(Token.StartTag startTag, HtmlTreeBuilder tb) {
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
        tb.insertElementFor(startTag);
        tb.transition(InFrameset);
    }
    return true;
}

private boolean processForm(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
        tb.error(this);
        return false;
    }
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertFormElement(startTag, true);
    return true;
}

private boolean processPlaintext(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(startTag);
    tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
    return true;
}

private boolean processButton(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("button")) {
        // close and reprocess
        tb.error(this);
        tb.processEndTag("button");
        tb.process(startTag);
    } else {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
    }
    return true;
}

private boolean processNobr(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    if (tb.inScope("nobr")) {
        tb.error(this);
        tb.processEndTag("nobr");
        tb.reconstructFormattingElements();
    }
    el = tb.insertElementFor(startTag);
    tb.pushActiveFormattingElements(el);
    return true;
}

private boolean processTable(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(startTag);
    tb.framesetOk(false);
    tb.transition(InTable);
    return true;
}

private boolean processInput(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.fragmentContextIs("select")) {
        tb.error(this);
        return false;
    }
    if (tb.inScope("select")) {
        tb.error(this);
        tb.popStackToClose("select");
    }
    tb.reconstructFormattingElements();
    el = tb.insertEmptyElementFor(startTag);
    if (!equalsIgnoreAsciiCase(el.attr("type"), "hidden"))
        tb.framesetOk(false);
    return true;
}

private boolean processHr(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags();
        if (tb.inScope("option") || tb.inScope("optgroup"))
            tb.error(this);
    }
    tb.insertEmptyElementFor(startTag);
    tb.framesetOk(false);
    return true;
}

private boolean processImage(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.getFromStack("svg") == null)
        return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
    else
        tb.insertElementFor(startTag);
    return true;
}

private boolean processTextarea(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    return true;
}

private boolean processXmp(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.reconstructFormattingElements();
    tb.framesetOk(false);
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    return true;
}

private boolean processIframe(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    return true;
}

private boolean processNoembed(Token.StartTag startTag, HtmlTreeBuilder tb) {
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    return true;
}

private boolean processNoscript(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.startNoscript(startTag);
    return true;
}

private boolean processSelect(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.fragmentContextIs("select")) {
        tb.error(this);
        return false;
    }
    if (tb.inScope("select")) {
        tb.error(this);
        tb.popStackToClose("select");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    tb.framesetOk(false);
    return true;
}

private boolean processMath(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
    return true;
}

private boolean processSvg(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
    return true;
}

private boolean processHeadings(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
        tb.error(this);
        tb.pop();
    }
    tb.insertElementFor(startTag);
    return true;
}

private boolean processPre(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(startTag);
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    return true;
}

private boolean processDdDt(Token.StartTag startTag, HtmlTreeBuilder tb) {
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
    tb.insertElementFor(startTag);
    return true;
}

private boolean processOption(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags("optgroup");
        if (tb.inScope("option"))
            tb.error(this);
    } else if (tb.currentElementIs("option")) {
        tb.processEndTag("option");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    return true;
}

private boolean processOptgroup(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags();
        if (tb.inScope("option") || tb.inScope("optgroup"))
            tb.error(this);
    } else if (tb.currentElementIs("option")) {
        tb.processEndTag("option");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    return true;
}

private boolean processRuby(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inScope("ruby")) {
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs("ruby"))
            tb.error(this);
    }
    tb.insertElementFor(startTag);
    return true;
}

private boolean processEmptyElements(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertEmptyElementFor(startTag);
    tb.framesetOk(false);
    return true;
}

private boolean processFormattingElements(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    el = tb.insertElementFor(startTag);
    tb.pushActiveFormattingElements(el);
    return true;
}

private boolean processDefault(Token.StartTag startTag, HtmlTreeBuilder tb) {
    Tag tag = tb.tagFor(startTag);
    TokeniserState textState = tag.textState();
    if (textState != null) {
        HandleTextState(startTag, tb, textState);
    } else if (inSorted(name, Constants.InBodyStartPClosers)) {
        if (tb.inButtonScope("p")) tb.processEndTag("p");
        tb.insertElementFor(startTag);
    } else if (inSorted(name, Constants.InBodyStartApplets)) {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        tb.insertMarkerToFormattingElements();
        tb.framesetOk(false);
    } else if (inSorted(name, Constants.InBodyStartMedia)) {
        tb.insertEmptyElementFor(startTag);
    } else {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    }
    return true;
}