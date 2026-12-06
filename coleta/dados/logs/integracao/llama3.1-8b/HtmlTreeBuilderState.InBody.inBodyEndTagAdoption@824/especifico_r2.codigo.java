// InBodyEndTagAdoption.java

public boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    String subject = t.asEndTag().normalName;
    tb.currentElement().removeFromActiveFormattingElements(t.asEndTag().normalName);
    tb.pop();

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

    return true;
}

// InBody.java

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName;

    if (name.equals("template"))
        return processTemplate(t, tb);

    if (name.equals("sarcasm") || name.equals("span"))
        return anyOtherEndTag(t, tb);

    if (name.equals("li"))
        return inBodyEndLi(t, tb);

    if (name.equals("body"))
        return inBodyEndBody(t, tb);

    if (name.equals("html"))
        return inBodyEndHtml(t, tb);

    if (name.equals("form"))
        return inBodyEndForm(t, tb);

    if (name.equals("p"))
        return inBodyEndP(t, tb);

    if (name.equals("dd") || name.equals("dt"))
        return inBodyEndDdDt(t, tb);

    if (name.equals("h1") || name.equals("h2") || name.equals("h3") || name.equals("h4") || name.equals("h5") || name.equals("h6"))
        return inBodyEndHeading(t, tb);

    if (name.equals("br"))
        return inBodyEndBr(t, tb);

    if (inSorted(name, InBodyEndClosers))
        return inBodyEndClosers(t, tb);

    if (inSorted(name, InBodyEndAdoptionFormatters))
        return inBodyEndAdoptionFormatters(t, tb);

    return anyOtherEndTag(t, tb);
}

// InBody.java

private boolean processTemplate(Token t, HtmlTreeBuilder tb) {
    tb.process(t, InHead);
    return true;
}

private boolean inBodyEndLi(Token t, HtmlTreeBuilder tb) {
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

private boolean inBodyEndBody(Token t, HtmlTreeBuilder tb) {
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

private boolean inBodyEndHtml(Token t, HtmlTreeBuilder tb) {
    if (!tb.onStack("body")) {
        tb.error(this);
        return false; // ignore
    } else {
        if (tb.onStackNot(InBodyEndOtherErrors))
            tb.error(this);
        tb.transition(AfterBody);
        return tb.process(t); // re-process
    }
}

private boolean inBodyEndForm(Token t, HtmlTreeBuilder tb) {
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

private boolean inBodyEndP(Token t, HtmlTreeBuilder tb) {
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

private boolean inBodyEndDdDt(Token t, HtmlTreeBuilder tb) {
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

private boolean inBodyEndHeading(Token t, HtmlTreeBuilder tb) {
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

private boolean inBodyEndBr(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.processStartTag("br");
    return false;
}

private boolean inBodyEndClosers(Token t, HtmlTreeBuilder tb) {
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
    return true;
}

private boolean inBodyEndAdoptionFormatters(Token t, HtmlTreeBuilder tb) {
    return inBodyEndTagAdoption(t, tb);
}

private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    final String name = t.asEndTag().normalName; // case insensitive search - goal is to preserve output case, not for the parse to be case sensitive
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