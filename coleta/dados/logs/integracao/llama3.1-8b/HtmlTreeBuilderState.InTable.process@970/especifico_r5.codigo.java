private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();
    switch (name) {
        case "a":
            if (tb.getActiveFormattingElement("a") != null) {
                tb.error(this);
                tb.processEndTag("a");
                Element remainingA = tb.getFromStack("a");
                if (remainingA != null) {
                    tb.removeFromActiveFormattingElements(remainingA);
                    tb.removeFromStack(remainingA);
                }
            }
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(tb.insertElementFor(startTag));
            break;
        case "span":
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            break;
        case "li":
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
        // ... (restante do código)
    }
    return true;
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
            // ... (restante do código)
    }
    return true;
}

private boolean processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    String data = character.getData();
    if (StringUtil.isBlank(data)) {
        tb.insertCharacterNode(character); // keep the token and its source range; no filtering needed
        return true;
    }

    tb.error(state);
    String whitespace = data.replaceAll("[^\\t\\n\\f\\r ]", ""); // ignore text, but keep whitespace in the same token
    if (!whitespace.isEmpty()) {
        character.data(whitespace); // reuse the token to keep its source range
        tb.insertCharacterNode(character);
    }
    return true;
}

private boolean isWhitespace(Token t) {
    if (t.isCharacter()) {
        String data = t.asCharacter().getData();
        return StringUtil.isBlank(data);
    }
    return false;
}

private void mergeAttributes(Token.StartTag source, Element dest) {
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

private void closeCell(HtmlTreeBuilder tb) {
    if (tb.inTableScope("td"))
        tb.processEndTag("td");
    else
        tb.processEndTag("th"); // only here if th or td in scope
}

private boolean breakoutToHtml(Token t, HtmlTreeBuilder tb) {
    while (!tb.getStack().isEmpty()) {
        Element current = tb.currentElement();
        if (isHtmlEl(current)
            || HtmlTreeBuilder.isMathmlTextIntegration(current)
            || HtmlTreeBuilder.isHtmlIntegration(current))
            break;
        tb.pop();
    }
    return processAsHtml(t, tb);
}

private boolean processAsHtml(Token t, HtmlTreeBuilder tb) {
    return tb.state().process(t, tb);
}