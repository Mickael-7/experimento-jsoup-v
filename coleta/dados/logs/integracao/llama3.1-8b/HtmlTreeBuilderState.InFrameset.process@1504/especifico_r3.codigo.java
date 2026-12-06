private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    String name = startTag.normalName();
    if (name.equals("html")) {
        return tb.process(t, InBody);
    } else if (name.equals("body")) {
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
        tb.transition(InBody);
    } else if (name.equals("frameset")) {
        tb.insertElementFor(startTag);
        tb.transition(InFrameset);
    } else if (inSorted(name, InBodyStartToHead)) {
        tb.error(this);
        Element head = tb.getHeadElement();
        tb.push(head);
        tb.process(t, InHead);
        tb.removeFromStack(head);
    } else if (name.equals("head")) {
        tb.error(this);
        return false;
    } else {
        return anythingElse(startTag, tb);
    }
}

private boolean anythingElse(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.processStartTag("body");
    tb.framesetOk(true);
    return tb.process(startTag);
}

private boolean processEndTag(String name, HtmlTreeBuilder tb) {
    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        case "sarcasm": // *sigh*
        case "span":
            return anyOtherEndTag(name, tb);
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
                return inBodyEndTagAdoption(name, tb);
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
                return anyOtherEndTag(name, tb);
            }
    }
    return true;
}

private boolean anyOtherEndTag(String name, HtmlTreeBuilder tb) {
    final ArrayList<Element> stack = tb.getStack();

    // deviate from spec slightly to speed when super deeply nested
    Element elFromStack = tb.getFromStack(name);
    if (elFromStack == null) {
        tb.error(this);
        return false;
    }

    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element node = stack.get(pos);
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
                // pop up to