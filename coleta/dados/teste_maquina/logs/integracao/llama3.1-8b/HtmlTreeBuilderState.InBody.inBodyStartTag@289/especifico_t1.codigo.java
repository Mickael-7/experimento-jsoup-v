private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();
    ArrayList<Element> stack = tb.getStack();

    if (isSpecial(startTag)) {
        return anythingElse(t, tb);
    }

    switch (name) {
        case "a":
            return processStartTagA(t, tb);
        case "span":
            return processStartTagSpan(t, tb);
        case "li":
            return processStartTagLi(t, tb);
        case "html":
            return processStartTagHtml(t, tb);
        case "body":
            return processStartTagBody(t, tb);
        case "frameset":
            return processStartTagFrameset(t, tb);
        case "form":
            return processStartTagForm(t, tb);
        case "plaintext":
            return processStartTagPlaintext(t, tb);
        case "button":
            return processStartTagButton(t, tb);
        case "nobr":
            return processStartTagNobr(t, tb);
        case "table":
            return processStartTagTable(t, tb);
        case "input":
            return processStartTagInput(t, tb);
        case "hr":
            return processStartTagHr(t, tb);
        case "image":
            return processStartTagImage(t, tb);
        case "textarea":
            return processStartTagTextarea(t, tb);
        case "xmp":
            return processStartTagXmp(t, tb);
        case "iframe":
            return processStartTagIframe(t, tb);
        case "noembed":
            return processStartTagNoembed(t, tb);
        case "noscript":
            return processStartTagNoscript(t, tb);
        case "select":
            return processStartTagSelect(t, tb);
        case "math":
            return processStartTagMath(t, tb);
        case "svg":
            return processStartTagSvg(t, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processStartTagHeading(t, tb);
        case "pre":
        case "listing":
            return processStartTagPre(t, tb);
        case "dd":
        case "dt":
            return processStartTagDdDt(t, tb);
        case "option":
            return processStartTagOption(t, tb);
        case "optgroup":
            return processStartTagOptgroup(t, tb);
        case "rb":
        case "rtc":
            return processStartTagRbRtc(t, tb);
        case "rp":
        case "rt":
            return processStartTagRpRt(t, tb);
        case "area":
        case "br":
        case "embed":
        case "keygen":
        case "wbr":
            return processStartTagEmpty(t, tb);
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
            return processStartTagFormatter(t, tb);
        default:
            return processStartTagDefault(t, tb);
    }
}

private boolean processStartTagA(Token t, HtmlTreeBuilder tb) {
    if (tb.getActiveFormattingElement("a") != null) {
        tb.error(this);
        tb.processEndTag("a");
    }
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    tb.pushActiveFormattingElements(tb.currentElement());
    return true;
}

private boolean processStartTagSpan(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processStartTagLi(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagHtml(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagBody(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagFrameset(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagForm(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagPlaintext(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
    return true;
}

private boolean processStartTagButton(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("button")) {
        // close and reprocess
        tb.error(this);
        tb.processEndTag("button");
        tb.process(t);
    } else {
        tb.reconstructFormattingElements();
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
    }
    return true;
}

private boolean processStartTagNobr(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagTable(Token t, HtmlTreeBuilder tb) {
    if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    tb.transition(InTable);
    return true;
}

private boolean processStartTagInput(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagHr(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagImage(Token t, HtmlTreeBuilder tb) {
    if (tb.getFromStack("svg") == null)
        return tb.process(t.name("img")); // change <image> to <img>, unless in svg
    else
        tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processStartTagTextarea(Token t, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processStartTagXmp(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.reconstructFormattingElements();
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processStartTagIframe(Token t, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processStartTagNoembed(Token t, HtmlTreeBuilder tb) {
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processStartTagNoscript(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.startNoscript(t.asStartTag());
    return true;
}

private boolean processStartTagSelect(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagMath(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(t.asStartTag(), Parser.NamespaceMathml);
    return true;
}

private boolean processStartTagSvg(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertForeignElementFor(t.asStartTag(), Parser.NamespaceSvg);
    return true;
}

private boolean processStartTagHeading(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagPre(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    tb.insertElementFor(t.asStartTag());
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    return true;
}

private boolean processStartTagDdDt(Token t, HtmlTreeBuilder tb) {
    tb.framesetOk(false);
    ArrayList<Element> stack = tb.getStack();
    final int bottom = stack.size() - 1;
    final int upper = bottom >= MaxStackScan ? bottom - MaxStackScan : 0;
    for (int i = bottom; i >= upper; i--) {
        Element el = stack.get(i);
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

private boolean processStartTagOption(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagOptgroup(Token t, HtmlTreeBuilder tb) {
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

private boolean processStartTagRbRtc(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("ruby")) {
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs("ruby"))
            tb.error(this);
    }
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processStartTagRpRt(Token t, HtmlTreeBuilder tb) {
    if (tb.inScope("ruby")) {
        tb.generateImpliedEndTags("rtc");
        if (!tb.currentElementIs("rtc") && !tb.currentElementIs("ruby"))
            tb.error(this);
    }
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processStartTagEmpty(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertEmptyElementFor(t.asStartTag());
    tb.framesetOk(false);
    return true;
}

private boolean processStartTagFormatter(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    Element el = tb.insertElementFor(t.asStartTag());
    tb.pushActiveFormattingElements(el);
    return true;
}

private boolean processStartTagDefault(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    tb.processStartTag("html");
    return tb.process(t);
}

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    String name = endTag.normalName();

    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        case "sarcasm": // *sigh*
        case "span":
            return anyOtherEndTag(t, tb);
        case "li":
            return processEndTagLi(t, tb);
        case "body":
            return processEndTagBody(t, tb);
        case "html":
            return processEndTagHtml(t, tb);
        case "form":
            return processEndTagForm(t, tb);
        case "p":
            return processEndTagP(t, tb);
        case "dd":
        case "dt":
            return processEndTagDdDt(t, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processEndTagHeading(t, tb);
        case "br":
            return processEndTagBr(t, tb);
        default:
            return anyOtherEndTag(t, tb);
    }
}

private boolean processEndTagLi(Token t, HtmlTreeBuilder tb) {
    if (!tb.inListItemScope(name)) {
        tb.error(this);
        return false;
    } else {
        tb.generateImpliedEndTags(name);
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
    }
    return true;
}

private boolean processEndTagBody(Token t, HtmlTreeBuilder tb) {
    if (!tb.inScope("body")) {
        tb.error(this);
        return false;
    } else {
        if (tb.onStackNot(InBodyEndOtherErrors))
            tb.error(this);
        tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
        tb.transition(AfterBody);
    }
    return true;
}

private boolean processEndTagHtml(Token t, HtmlTreeBuilder tb) {
    if (!tb.onStack("body")) {
        tb.error(this);
        return false; // ignore
    } else {
        if (tb.onStackNot(InBodyEndOtherErrors))
            tb.error(this);
        tb.transition(AfterBody);
        return tb.process(t); // re-process
    }
    return true;
}

private boolean processEndTagForm(Token t, HtmlTreeBuilder tb) {
    if (!tb.isParsingTemplateContents()) {
        Element currentForm = tb.getFormElement();
        tb.setFormElement(null);
        if (currentForm == null || !tb.inScope(name)) {
            tb.error(this);
            return false;
        }
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(name))
            tb.error(this);
        // remove currentForm from stack. will shift anything under up.
        tb.removeFromStack(currentForm);
    } else { // template on stack
        if (!tb.inScope(name)) {
            tb.error(this);
            return false;
        }
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(name)) tb.error(this);
        tb.popStackToClose(name);
    }
    return true;
}

private boolean processEndTagP(Token t, HtmlTreeBuilder tb) {
    if (!tb.inButtonScope(name)) {
        tb.error(this);
        tb.processStartTag(name); // if no p to close, creates an empty <p></p>
        return tb.process(endTag);
    } else {
        tb.generateImpliedEndTags(name);
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
    }
    return true;
}

private boolean processEndTagDdDt(Token t, HtmlTreeBuilder tb) {
    if (!tb.inScope(name)) {
        tb.error(this);
        return false;
    } else {
        tb.generateImpliedEndTags(name);
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
    }
    return true;
}

private boolean processEndTagHeading(Token t, HtmlTreeBuilder tb) {
    if (!tb.hasHeadingInScope()) {
        tb.error(this);
        return false;
    } else {
        tb.generateImpliedEndTags(name);
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(Constants.Headings);
    }
    return true;
}

private boolean processEndTagBr(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.processStartTag("br");
    return false;
}

private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    final String name = t.asEndTag().normalName; // case insensitive search - goal is to preserve output case, not for the parse to close

    // deviate from spec slightly to speed when super deeply nested
    Element elFromStack = tb.getFromStack(name);
    if (elFromStack == null) {
        tb.error(this);
        return false;
    }

    for (int pos = tb.getStack().size() - 1; pos >= 0; pos--) {
        Element node = tb.getStack().get(pos);
        if (node.nameIs(name)) {
            tb.generateImpliedEndTags(name);
            if (!tb.currentElementIs(name))
                tb.error(this);
            tb.popStackToClose(name);
            break;
        } else {
            if (isSpecial(node)) {
                tb.error(this);
                return false;
            }
        }
    }
    return true;
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    tb.processStartTag("html");
    return tb.process(t);
}