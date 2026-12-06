private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    if (name.equals("a")) {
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
    } else if (name.equals("span")) {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    } else if (name.equals("li")) {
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
    } else if (name.equals("html")) {
        tb.error(this);
        if (tb.onStack("template")) return false; // ignore
        // otherwise, merge attributes onto real html (if present)
        stack = tb.getStack();
        if (stack.size() > 0) {
            Element html = tb.getStack().get(0);
            mergeAttributes(startTag, html);
        }
    } else if (name.equals("body")) {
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
    } else if (name.equals("frameset")) {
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
    } else if (name.equals("form")) {
        if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
            tb.error(this);
            return false;
        }
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertFormElement(startTag, true);
    } else if (name.equals("plaintext")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
    } else if (name.equals("button")) {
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
    } else if (name.equals("nobr")) {
        tb.reconstructFormattingElements();
        if (tb.inScope("nobr")) {
            tb.error(this);
            tb.processEndTag("nobr");
            tb.reconstructFormattingElements();
        }
        el = tb.insertElementFor(startTag);
        tb.pushActiveFormattingElements(el);
    } else if (name.equals("table")) {
        if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
        tb.transition(InTable);
    } else if (name.equals("input")) {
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
    } else if (name.equals("hr")) {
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
    } else if (name.equals("image")) {
        if (tb.getFromStack("svg") == null)
            return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
        else
            tb.insertElementFor(startTag);
    } else if (name.equals("textarea")) {
        tb.tokeniser.ignoreLeadingLf();
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    } else if (name.equals("xmp")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.reconstructFormattingElements();
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    } else if (name.equals("iframe")) {
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    } else if (name.equals("noembed")) {
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    } else if (name.equals("noscript")) {
        tb.reconstructFormattingElements();
        tb.startNoscript(startTag);
    } else if (name.equals("select")) {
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
    } else if (name.equals("math")) {
        tb.reconstructFormattingElements();
        tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
    } else if (name.equals("svg")) {
        tb.reconstructFormattingElements();
        tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
    } else if (inSorted(name, Constants.Headings)) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
            tb.error(this);
            tb.pop();
        }
        tb.insertElementFor(startTag);
    } else if (inSorted(name, Constants.InBodyStartPreListing)) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.tokeniser.ignoreLeadingLf();
        tb.framesetOk(false);
    } else if (inSorted(name, Constants.DdDt)) {
        tb.framesetOk(false);
        stack = tb.getStack();
        final int bottom = stack.size() - 1;
        final int upper = bottom >= Constants.MaxStackScan ? bottom - Constants.MaxStackScan : 0;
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
    } else if (name.equals("option")) {
        if (tb.inScope("select")) {
            tb.generateImpliedEndTags("optgroup");
            if (tb.inScope("option"))
                tb.error(this);
        } else if (tb.currentElementIs("option")) {
            tb.processEndTag("option");
        }
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    } else if (name.equals("optgroup")) {
        if (tb.inScope("select")) {
            tb.generateImpliedEndTags();
            if (tb.inScope("option") || tb.inScope("optgroup"))
                tb.error(this);
        } else if (tb.currentElementIs("option")) {
            tb.processEndTag("option");
        }
        tb.reconstructFormattingElements();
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