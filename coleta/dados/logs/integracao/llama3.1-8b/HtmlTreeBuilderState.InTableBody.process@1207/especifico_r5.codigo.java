private boolean processStartTag(Token.StartTag startTag) {
    String name = startTag.normalName();
    if (name.equals("html")) {
        return false;
    } else if (name.equals("body")) {
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
        return true;
    } else if (name.equals("frameset")) {
        tb.insertElementFor(startTag);
        return true;
    } else if (inSorted(name, InBodyStartToHead)) {
        tb.error(this);
        Element head = tb.getHeadElement();
        tb.push(head);
        tb.process(t, InHead);
        tb.removeFromStack(head);
        return true;
    } else if (name.equals("head")) {
        tb.error(this);
        return false;
    } else {
        tb.processStartTag(name);
        return true;
    }
}

private boolean processEndTag(String name) {
    if (inSorted(name, InBodyEndAdoptionFormatters)) {
        return inBodyEndTagAdoption(t, tb);
    } else if (inSorted(name, InBodyEndClosers)) {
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
    } else if (inSorted(name, InBodyStartApplets)) {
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
    return true;
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.processWithFosterInserts(t);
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
            tb.insertForeignElementFor(startTag