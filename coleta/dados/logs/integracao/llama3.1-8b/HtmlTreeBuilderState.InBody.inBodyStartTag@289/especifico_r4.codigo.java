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
            stack = tb.getStack();
            if (stack.size() < 2 || !stack.get(1).nameIs("body") || tb.onStack("template")) {
                return false; // ignore
            } else {
                tb.framesetOk(false);
                // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
                Element body = tb.getFromStack("body");
                if (body != null) mergeAttributes(startTag, body);
            }
            break;
        case "frameset":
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
            break;
        case "form":
            if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
                tb.error(this);
                return false;
            }
            if (tb.inButtonScope("p")) {
                tb.closeElement("p");
            }
            tb.insertFormElement(startTag, true);
            break;
        case "plaintext":
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
            break;
        case "button":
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
            break;
        case "nobr":
            tb.reconstructFormattingElements();
            if (tb.inScope("nobr")) {
                tb.error(this);
                tb.processEndTag("nobr");
                tb.reconstructFormattingElements();
            }
            el = tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(el);
            break;
        case "table":
            if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            tb.framesetOk(false);
            tb.transition(InTable);
            break;
        case "input":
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
            break;
        case "hr":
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
            break;
        case "image":
            if (tb.getFromStack("svg") == null)
                return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
            else
                tb.insertElementFor(startTag);
            break;
        case "textarea":
            tb.tokeniser.ignoreLeadingLf();
            tb.framesetOk(false);
            HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
            break;
        case "xmp":
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.reconstructFormattingElements();
            tb.framesetOk(false);
            HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
            break;
        case "iframe":
            tb.framesetOk(false);
            HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
            break;
        case "noembed":
            HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
            break;
        case "noscript":
            tb.reconstructFormattingElements();
            tb.startNoscript(startTag);
            break;
        case "select":
            if (tb.fragmentContextIs("select")) {
                tb.error(this);
                return false;
            }
            if (tb.inScope("select")) {
                tb.error(this);
                tb.popStackToClose("select");
                break;
            }
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            tb.framesetOk(false);
            break;
        case "math":
            tb.reconstructFormattingElements();
            tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
            break;
        case "svg":
            tb.reconstructFormattingElements();
            tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
            break;
        // static final String[] Headings = new String[]{"h1", "h2", "h3", "h4", "h5", "h6"};
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
                tb.error(this);
                tb.pop();
            }
            tb.insertElementFor(startTag);
            break;
        // static final String[] InBodyStartPreListing = new String[]{"listing", "pre"};
        case "pre":
        case "listing":
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            tb.tokeniser.ignoreLeadingLf();
            tb.framesetOk(false);
            break;
        // static final String[] DdDt = new String[]{"dd", "dt"};
        case "dd":
        case "dt":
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
            break;

        case "option":
            if (tb.inScope("select")) {
                tb.generateImpliedEndTags("optgroup");
                if (tb.inScope("option"))
                    tb.error(this);
            } else if (tb.currentElementIs("option")) {
                tb.processEndTag("option");
            }
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            break;

        case "optgroup":
            if (tb.inScope("select")) {
                tb.generateImpliedEndTags();
                if (tb.inScope("option") || tb.inScope("optgroup"))
                    tb.error(this);
            } else if (tb.currentElementIs("option")) {
                tb.processEndTag("option");
            }
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            break;

        case "rb":
        case "rtc":
            if (tb.inScope("ruby")) {
                tb.generateImpliedEndTags();
                if (!tb.currentElementIs("ruby"))
                    tb.error(this);
            }
            tb.insertElementFor(startTag);
            break;

        case "rp":
        case "rt":
            if (tb.inScope("ruby")) {
                tb.generateImpliedEndTags("rtc");
                if (!tb.currentElementIs("rtc") && !tb.currentElementIs("ruby"))
                    tb.error(this);
            }
            tb.insertElementFor(startTag);
            break;

        // InBodyStartEmptyFormatters:
        case "area":
        case "br":
        case "embed":
        case "img":
        case "keygen":
        case "wbr":
            tb.reconstructFormattingElements();
            tb.insertEmptyElementFor(startTag);
            tb.framesetOk(false);
            break;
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
            tb.reconstructFormattingElements();
            el = tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(el);
            break;
        default:
            if (inSorted(name, Constants.InBodyStartToHead))
                return tb.process(t, InHead);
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
            } else if (inSorted(name, Constants.InBodyStartDrop)) {
                tb.error(this);
                return false;
            } else {
                tb.reconstructFormattingElements();
                tb.insertElementFor(startTag);
            }
    }
    return new InBodyStartTagHandler(t, tb).handle();
}

private static class InBodyStartTagHandler {
    private final Token token;
    private final HtmlTreeBuilder tb;

    public InBodyStartTagHandler(Token token, HtmlTreeBuilder tb) {
        this.token = token;
        this.tb = tb;
    }

    public boolean handle() {
        final Token.StartTag startTag = token.asStartTag();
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
                stack = tb.getStack();
                if (stack.size() < 2 || !stack.get(1).nameIs("body") || tb.onStack("template")) {
                    return false; // ignore
                } else {
                    tb.framesetOk(false);
                    // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
                    Element body = tb.getFromStack("body");
                    if (body != null) mergeAttributes(startTag, body);
                }
                break;
            case "frameset":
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
                break;
            case "form":
                if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
                    tb.error(this);
                    return false;
                }
                if (tb.inButtonScope("p")) {
                    tb.closeElement("p");
                }
                tb.insertFormElement(startTag, true);
                break;
            case "plaintext":
                if (tb.inButtonScope("p")) {
                    tb.processEndTag("p");
                }
                tb.insertElementFor(startTag);
                tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
                break;
            case "button":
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
                break;
            case "nobr":
                tb.reconstructFormattingElements();
                if (tb.inScope("nobr")) {
                    tb.error(this);
                    tb.processEndTag("nobr");
                    tb.reconstructFormattingElements();
                }
                el = tb.insertElementFor(startTag);
                tb.pushActiveFormattingElements(el);
                break;
            case "table":
                if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
                    tb.processEndTag("p");
                }
                tb.insertElementFor(startTag);
                tb.framesetOk(false);
                tb.transition(InTable);
                break;
            case "input":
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
                break;
            case "hr":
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
                break;
            case "image":
                if (tb.getFromStack("svg") == null)
                    return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
                else
                    tb.insertElementFor(startTag);
                break;
            case "textarea":
                tb.tokeniser.ignoreLeadingLf();
                tb.framesetOk(false);
                HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                break;
            case "xmp":
                if (tb.inButtonScope("p")) {
                    tb.processEndTag("p");
                }
                tb.reconstructFormattingElements();
                tb.framesetOk(false);
                HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                break;
            case "iframe":
                tb.framesetOk(false);
                HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                break;
            case "noembed":
                HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                break;
            case "noscript":
                tb.reconstructFormattingElements();
                tb.startNoscript(startTag);
                break;
            case "select":
                if (tb.fragmentContextIs("select")) {
                    tb.error(this);
                    return false;
                }
                if (tb.inScope("select")) {
                    tb.error(this);
                    tb.popStackToClose("select");
                    break;
                }
                tb.reconstructFormattingElements();
                tb.insertElementFor(startTag);
                tb.framesetOk(false);
                break;
            case "math":
                tb.reconstructFormattingElements();
                tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
                break;
            case "svg":
                tb.reconstructFormattingElements();
                tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
                break;
            // static final String[] Headings = new String[]{"h1", "h2", "h3", "h4", "h5", "h6"};
            case "h1":
            case "h2":
            case "h3":
            case "h4":
            case "h5":
            case "h6":
                if (tb.inButtonScope("p")) {
                    tb.processEndTag("p");
                }
                if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
                    tb.error(this);
                    tb.pop();
                }
                tb.insertElementFor(startTag);
                break;
            // static final String[] InBodyStartPreListing = new String[]{"listing", "pre"};
            case "pre":
            case "listing":
                if (tb.inButtonScope("p")) {
                    tb.processEndTag("p");
                }
                tb.insertElementFor(startTag);
                tb.tokeniser.ignoreLeadingLf();
                tb.framesetOk(false);
                break;
            // static final String[] DdDt = new String[]{"dd", "dt"};
            case "dd":
            case "dt":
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
                break;

            case "option":
                if (tb.inScope("select")) {
                    tb.generateImpliedEndTags("optgroup");
                    if (tb.inScope("option"))
                        tb.error(this);
                } else if (tb.currentElementIs("option")) {
                    tb.processEndTag("option");
                }
                tb.reconstructFormattingElements();
                tb.insertElementFor(startTag);
                break;

            case "optgroup":
                if (tb.inScope("select")) {
                    tb.generateImpliedEndTags();
                    if (tb.inScope("option") || tb.inScope("optgroup"))
                        tb.error(this);
                } else if (tb.currentElementIs("option")) {
                    tb.processEndTag("option");
                }
                tb.reconstructFormattingElements();
                tb.insertElementFor(startTag);
                break;

            case "rb":
            case "rtc":
                if (tb.inScope("ruby")) {
                    tb.generateImpliedEndTags();
                    if (!tb.currentElementIs("ruby"))
                        tb.error(this);
                }
                tb.insertElementFor(startTag);
                break;

            case "rp":
            case "rt":
                if (tb.inScope("ruby")) {
                    tb.generateImpliedEndTags("rtc");
                    if (!tb.currentElementIs("rtc") && !tb.currentElementIs("ruby"))
                        tb.error(this);
                }
                tb.insertElementFor(startTag);
                break;

            // InBodyStartEmptyFormatters:
            case "area":
            case "br":
            case "embed":
            case "img":
            case "keygen":
            case "wbr":
                tb.reconstructFormattingElements();
                tb.insertEmptyElementFor(startTag);
                tb.framesetOk(false);
                break;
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
                tb.reconstructFormattingElements();
                el = tb.insertElementFor(startTag);
                tb.pushActiveFormattingElements(el);
                break;
            default:
                if (inSorted(name, Constants.InBodyStartToHead))
                    return tb.process(t, InHead);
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
                } else if (inSorted(name, Constants.InBodyStartDrop)) {
                    tb.error(this);
                    return false;
                } else {
                    tb.reconstructFormattingElements();
                    tb.insertElementFor(startTag);
                }
        }
        return true;
    }
}

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();

    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        case "sarcasm": // *sigh*
        case "span":
            // same as final fall through, but saves short circuit
            return anyOtherEndTag(t, tb);
        case "li":
            if (!tb.inListItemScope(name)) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(name);
                if (!tb.currentElementIs(name))
                    tb.error(this);
                tb.popStackToClose(name);
            }
            break;
        case "body":
            if (!tb.inScope("body")) {
                tb.error(this);
                return false;
            } else {
                if (tb.onStackNot(InBodyEndOtherErrors))
                    tb.error(this);
                tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
                tb.transition(AfterBody);
            }
            break;
        case "html":
            if (!tb.onStack("body")) {
                tb.error(this);
                return false; // ignore
            } else {
                if (tb.onStackNot(InBodyEndOtherErrors))
                    tb.error(this);
                tb.transition(AfterBody);
                return tb.process(t); // re-process
            }

        case "form":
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
            break;
        case "p":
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
            break;
        case "dd":
        case "dt":
            if (!tb.inScope(name)) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(name);
                if (!tb.currentElementIs(name))
                    tb.error(this);
                tb.popStackToClose(name);
            }
            break;
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            if (!tb.hasHeadingInScope()) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(name);
                if (!tb.currentElementIs(name))
                    tb.error(this);
                tb.popStackToClose(Constants.Headings);
            }
            break;
        case "br":
            tb.error(this);
            tb.processStartTag("br");
            return false;
        default:
            // todo - move rest to switch if desired
            if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
                return inBodyEndTagAdoption(t, tb);
            } else if (inSorted(name, Constants.InBodyEndClosers)) {
                if (!tb.inScope(name)) {
                    // nothing to close
                    tb.error(this);
                    return false;
                } else {
                    tb.generateImpliedEndTags();
                    if (!tb.currentElementIs(name))
                        tb.error(this);
                    tb.popStackToClose(name);
                }
            } else if (inSorted(name, Constants.InBodyStartApplets)) {
                if (!tb.inScope("name")) {
                    if (!tb.inScope(name)) {
                        tb.error(this);
                        return false;
                    }
                    tb.generateImpliedEndTags();
                    if (!tb.currentElementIs(name))
                        tb.error(this);
                    tb.popStackToClose(name);
                    tb.clearFormattingElementsToLastMarker();
                }
            } else {
                return anyOtherEndTag(t, tb);
            }
    }
    return true;
}

private static class InBodyEndTagHandler {
    private final Token token;
    private final HtmlTreeBuilder tb;

    public InBodyEndTagHandler(Token token, HtmlTreeBuilder tb) {
        this.token = token;
        this.tb = tb;
    }

    public boolean handle() {
        final Token.EndTag endTag = token.asEndTag();
        final String name = endTag.normalName();

        switch (name) {
            case "template":
                tb.process(token, InHead);
                break;
            case "sarcasm": // *sigh*
            case "span":
                // same as final fall through, but saves short circuit
                return anyOtherEndTag(token, tb);
            case "li":
                if (!tb.inListItemScope(name)) {
                    tb.error(this);
                    return false;
                } else {
                    tb.generateImpliedEndTags(name);
                    if (!tb.currentElementIs(name))
                        tb.error(this);
                    tb.popStackToClose(name);
                }
                break;
            case "body":
                if (!tb.inScope("body")) {
                    tb.error(this);
                    return false;
                } else {
                    if (tb.onStackNot(InBodyEndOtherErrors))
                        tb.error(this);
                    tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close;