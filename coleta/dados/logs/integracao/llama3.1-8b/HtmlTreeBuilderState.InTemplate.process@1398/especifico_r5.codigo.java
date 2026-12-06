// ...

private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    // Move as condições para métodos privados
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
        // static final String[] Headings = new String[]{"h1", "h2", "h3", "h4", "h5", "h6"};
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processHeading(startTag, tb);
        // static final String[] InBodyStartPreListing = new String[]{"listing", "pre"};
        case "pre":
        case "listing":
            return processPre(startTag, tb);
        // static final String[] DdDt = new String[]{"dd", "dt"};
        case "dd":
        case "dt":
            return processDdDt(startTag, tb);
        case "option":
            return processOption(startTag, tb);
        case "optgroup":
            return processOptgroup(startTag, tb);
        case "rb":
        case "rtc":
            return processRbRtc(startTag, tb);
        case "rp":
        case "rt":
            return processRpRt(startTag, tb);
        // InBodyStartEmptyFormatters:
        case "area":
        case "br":
        case "embed":
        case "keygen":
        case "wbr":
            return processEmptyElement(startTag, tb);
        // Formatters:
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
            return processFormatter(startTag, tb);
        default:
            return processDefault(startTag, tb);
    }
}

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();

    switch (name) {
        case "template":
            return processTemplate(endTag, tb);
        case "sarcasm": // *sigh*
        case "span":
            return processSarcasticSpan(endTag, tb);
        case "li":
            return processLi(endTag, tb);
        case "body":
            return processBodyEnd(endTag, tb);
        case "html":
            return processHtmlEnd(endTag, tb);
        case "form":
            return processFormEnd(endTag, tb);
        case "p":
            return processP(endTag, tb);
        case "dd":
        case "dt":
            return processDdDtEnd(endTag, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processHeadingEnd(endTag, tb);
        case "br":
            return processBr(endTag, tb);
        default:
            return processOtherEndTag(endTag, tb);
    }
}

// ...

private boolean processA(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.getActiveFormattingElement("a") != null) {
        tb.error(this);
        tb.processEndTag("a");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    tb.pushActiveFormattingElements(startTag);
    return true;
}

private boolean processSpan(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    return true;
}

private boolean processLi(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    return true;
}

private boolean processHtml(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    if (tb.onStack("template")) return false;
    // otherwise, merge attributes onto real html (if present)
    tb.mergeAttributes(startTag, tb.getFromStack("html"));
    return true;
}

private boolean processBody(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    if (tb.onStack("template")) return false;
    // otherwise, merge attributes onto real body (if present)
    tb.mergeAttributes(startTag, tb.getFromStack("body"));
    return true;
}

private boolean processFrameset(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processForm(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
        tb.error(this);
        return false;
    }
    tb.insertFormElement(startTag, true);
    return true;
}

private boolean processPlaintext(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    tb.HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    return true;
}

private boolean processButton(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("button")) {
        tb.error(this);
        tb.processEndTag("button");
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
    }
    tb.insertElementFor(startTag);
    tb.pushActiveFormattingElements(startTag);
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
    tb.insertEmptyElementFor(startTag);
    if (!equalsIgnoreAsciiCase(tb.currentElement().attr("type"), "hidden"))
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
    tb.HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    return true;
}

private boolean processXmp(Token.StartTag startTag, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {