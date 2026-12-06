private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;

    if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
        tb.pop();
        return true;
    }

    for (int outer = 0; outer < 8; outer++) {
        Element formatEl = tb.getActiveFormattingElement(subject);
        if (formatEl == null)
            return anyOtherEndTag(t, tb);

        ArrayList<Element> stack = tb.getStack();
        int formatPos = stack.lastIndexOf(formatEl);
        if (formatPos == -1) {
            tb.error(this);
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        if (!tb.inScope(formatEl)) {
            tb.error(this);
            return false;
        }

        if (tb.currentElement() != formatEl)
            tb.error(this);

        Element furthestBlock = null;
        int blockPos = formatPos + 1;
        for (; blockPos < stack.size(); blockPos++) {
            Element el = stack.get(blockPos);
            if (isSpecial(el)) {
                furthestBlock = el;
                break;
            }
        }

        if (furthestBlock == null) {
            while (tb.currentElement() != formatEl)
                tb.pop();
            tb.pop();
            tb.removeFromActiveFormattingElements(formatEl);
            return true;
        }

        Element commonAncestor = stack.get(formatPos - 1);

        Element bookmark = formatEl;
        Element lastNode = furthestBlock;
        int inner = 0;

        for (int nodePos = blockPos - 1; ; nodePos--) {
            inner++;
            Element node = stack.get(nodePos);
            if (node == formatEl) break;

            if (inner > 3)
                tb.removeFromActiveFormattingElements(node);

            if (!tb.isInActiveFormattingElements(node)) {
                tb.removeFromStack(node);
                continue;
            }

            Element replacement = tb.recreateElement(node);
            tb.replaceActiveFormattingElement(node, replacement);
            stack.set(nodePos, replacement);
            node = replacement;

            if (lastNode == furthestBlock)
                bookmark = node;

            node.appendChild(lastNode);
            lastNode = node;
        }

        tb.insertAdopted(lastNode, commonAncestor);
        Element replacement = tb.recreateElement(formatEl);
        replacement.appendChildren(furthestBlock.childNodes());
        furthestBlock.appendChild(replacement);
        tb.replaceFormattingElement(formatEl, replacement, bookmark);
        tb.removeFromStack(formatEl);
        tb.insertOnStackAfter(furthestBlock, replacement);
    }
    return true;
}

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName;

    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        case "sarcasm": // *sigh*
        case "span":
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

private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName; // case insensitive search - goal is to preserve output case, not for the parse to be case sensitive
    ArrayList<Element> stack = tb.getStack();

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
            tb.closeElement("p");
        }
        tb.insertFormElement(startTag, true);
    } else if (name.equals("plaintext")) {
        if (tb.inButtonScope("p")) {
            tb.process