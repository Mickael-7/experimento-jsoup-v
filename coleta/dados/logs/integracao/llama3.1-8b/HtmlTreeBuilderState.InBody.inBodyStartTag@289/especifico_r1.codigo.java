private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    switch (name) {
        case "a":
            processStartTagA(t, tb);
            break;
        case "span":
            processStartTagSpan(t, tb);
            break;
        case "li":
            processStartTagLi(t, tb);
            break;
        case "html":
            processStartTagHtml(t, tb);
            break;
        case "body":
            processStartTagBody(t, tb);
            break;
        case "frameset":
            processStartTagFrameset(t, tb);
            break;
        case "form":
            processStartTagForm(t, tb);
            break;
        case "plaintext":
            processStartTagPlaintext(t, tb);
            break;
        case "button":
            processStartTagButton(t, tb);
            break;
        case "nobr":
            processStartTagNobr(t, tb);
            break;
        case "table":
            processStartTagTable(t, tb);
            break;
        case "input":
            processStartTagInput(t, tb);
            break;
        case "hr":
            processStartTagHr(t, tb);
            break;
        case "image":
            processStartTagImage(t, tb);
            break;
        case "textarea":
            processStartTagTextarea(t, tb);
            break;
        case "xmp":
            processStartTagXmp(t, tb);
            break;
        case "iframe":
            processStartTagIframe(t, tb);
            break;
        case "noembed":
            processStartTagNoembed(t, tb);
            break;
        case "noscript":
            processStartTagNoscript(t, tb);
            break;
        case "select":
            processStartTagSelect(t, tb);
            break;
        case "math":
            processStartTagMath(t, tb);
            break;
        case "svg":
            processStartTagSvg(t, tb);
            break;
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            processStartTagHeading(t, tb);
            break;
        case "pre":
        case "listing":
            processStartTagPre(t, tb);
            break;
        case "dd":
        case "dt":
            processStartTagDdDt(t, tb);
            break;
        case "option":
            processStartTagOption(t, tb);
            break;
        case "optgroup":
            processStartTagOptgroup(t, tb);
            break;
        case "rb":
        case "rtc":
            processStartTagRuby(t, tb);
            break;
        case "rp":
        case "rt":
            processStartTagRuby(t, tb);
            break;
        case "area":
        case "br":
        case "embed":
        case "img":
        case "keygen":
        case "wbr":
            processStartTagEmpty(t, tb);
            break;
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
            processStartTagFormatter(t, tb);
            break;
        default:
            processStartTagDefault(t, tb);
    }
    return true;
}

private void processStartTagA(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagSpan(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
}

private void processStartTagLi(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagHtml(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    if (tb.onStack("template")) return false; // ignore
    // otherwise, merge attributes onto real html (if present)
    stack = tb.getStack();
    if (stack.size() > 0) {
        Element html = tb.getStack().get(0);
        mergeAttributes(startTag, html);
    }
}

private void processStartTagBody(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagFrameset(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagForm(Token t, HtmlTreeBuilder tb) {
    if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
        tb.error(this);
        return false;
    }
    if (tb.inButtonScope("p")) {
        tb.closeElement("p");
    }
    tb.insertFormElement(startTag, true);
}

private void processStartTagPlaintext(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(startTag);
    tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
}

private void processStartTagButton(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagNobr(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    if (tb.inScope("nobr")) {
        tb.error(this);
        tb.processEndTag("nobr");
        tb.reconstructFormattingElements();
    }
    el = tb.insertElementFor(startTag);
    tb.pushActiveFormattingElements(el);
}

private void processStartTagTable(Token t, HtmlTreeBuilder tb) {
    if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(startTag);
    tb.framesetOk(false);
    tb.transition(InTable);
}

private void processStartTagInput(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagHr(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagImage(Token t, HtmlTreeBuilder tb) {
    if (tb.getFromStack("svg") == null)
        return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
    else
        tb.insertElementFor(startTag);
}

private void processStartTagTextarea(Token t, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
}

private void processStartTagXmp(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.reconstructFormattingElements();
    tb.framesetOk(false);
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
}

private void processStartTagIframe(Token t, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
}

private void processStartTagNoembed(Token t, HtmlTreeBuilder tb) {
    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
}

private void processStartTagNoscript(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.startNoscript(startTag);
}

private void processStartTagSelect(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagMath(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
}

private void processStartTagSvg(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
}

private void processStartTagHeading(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
        tb.error(this);
        tb.pop();
    }
    tb.insertElementFor(startTag);
}

private void processStartTagPre(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(startTag);
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
}

private void processStartTagDdDt(Token t, HtmlTreeBuilder tb) {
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
}

private void processStartTagOption(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags("optgroup");
        if (tb.inScope("option"))
            tb.error(this);
    } else if (tb.currentElementIs("option")) {
        tb.processEndTag("option");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
}

private void processStartTagOptgroup(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags();
        if (tb.inScope("option") || tb.inScope("optgroup"))
            tb.error(this);
    } else if (tb.currentElementIs("option")) {
        tb.processEndTag("option");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
}

private void processStartTagRuby(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("ruby")) {
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs("ruby"))
            tb.error(this);
    }
    tb.insertElementFor(startTag);
}

private void processStartTagEmpty(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertEmptyElementFor(startTag);
    tb.framesetOk(false);
}

private void processStartTagFormatter(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    el = tb.insertElementFor(startTag);
    tb.pushActiveFormattingElements(el);
}

private void processStartTagDefault(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
}

private static void mergeAttributes(Token.StartTag source, Element dest) {
    if (!source.hasAttributes()) return;
    Attributes destAttrs = dest.attributes();
    source.finaliseAttributeRanges(source.treeBuilder.settings);
    for (Attribute attr : source.attributes) { // only iterates public attributes
        if (destAttrs.size() >= Token.Tag.MaxAttributes) break; // repeated html and body tags share the same limit as a single start tag
        if (!destAttrs.hasKey(attr.getKey())) {
            Range.AttributeRange range = attr.sourceRange(); // grab before its parent changes
            destAttrs.put(attr);
            NodeInternals.attributeRange(destAttrs, attr.getKey(), range);
        }
    }
}