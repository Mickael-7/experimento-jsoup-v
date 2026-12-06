private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();

    switch (name) {
        case "a":
            if (tb.getActiveFormattingElement("a") != null) {
                tb.error(this);
                tb.processEndTag("a");
                tb.removeFromActiveFormattingElements(tb.getActiveFormattingElement("a"));
            }
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(tb.getActiveFormattingElement("a"));
            break;
        case "span":
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            break;
        case "li":
            tb.framesetOk(false);
            tb.processElementsBeforeLi(startTag, tb);
            tb.insertElementFor(startTag);
            break;
        case "html":
            tb.error(this);
            tb.processElementsBeforeHtml(startTag, tb);
            break;
        case "body":
            tb.error(this);
            tb.processElementsBeforeBody(startTag, tb);
            break;
        case "frameset":
            tb.error(this);
            tb.processElementsBeforeFrameset(startTag, tb);
            break;
        case "form":
            if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
                tb.error(this);
                return false;
            }
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertFormElement(startTag, true);
            break;
        case "plaintext":
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            tb.tokeniser.transition(TokeniserState.PLAINTEXT);
            break;
        case "button":
            if (tb.inButtonScope("button")) {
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
            tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(tb.getActiveFormattingElement("nobr"));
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
            tb.insertEmptyElementFor(startTag);
            if (!equalsIgnoreAsciiCase(tb.getActiveFormattingElement("input").attr("type"), "hidden"))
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
        case "pre":
        case "listing":
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            tb.tokeniser.ignoreLeadingLf();
            tb.framesetOk(false);
            break;
        case "dd":
        case "dt":
            tb.framesetOk(false);
            tb.processElementsBeforeDdDt(startTag, tb);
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
            tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(tb.getActiveFormattingElement(name));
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

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    String name = endTag.normal