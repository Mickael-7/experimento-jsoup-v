private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    if (name.equals("html")) {
        tb.error(this);
        if (tb.onStack("template")) return false; // ignore
        // otherwise, merge attributes onto real html (if present)
        ArrayList<Element> stack = tb.getStack();
        if (stack.size() > 0) {
            Element html = tb.getStack().get(0);
            mergeAttributes(startTag, html);
        }
        return true;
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
        return true;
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
        return true;
    } else if (name.equals("form")) {
        if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
            tb.error(this);
            return false;
        }
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertFormElement(startTag, true);
        return true;
    } else if (name.equals("plaintext")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
        return true;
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
        return true;
    } else if (name.equals("nobr")) {
        tb.reconstructFormattingElements();
        if (tb.inScope("nobr")) {
            tb.error(this);
            tb.processEndTag("nobr");
            tb.reconstructFormattingElements();
        }
        tb.insertElementFor(startTag);
        tb.pushActiveFormattingElements(startTag);
        return true;
    } else if (name.equals("table")) {
        if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
        tb.transition(InTable);
        return true;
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
        tb.insertEmptyElementFor(startTag);
        if (!equalsIgnoreAsciiCase(startTag.attributes.get("type"), "hidden"))
            tb.framesetOk(false);
        return true;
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
        return true;
    } else if (name.equals("image")) {
        if (tb.getFromStack("svg") == null)
            return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
        else
            tb.insertElementFor(startTag);
        return true;
    } else if (name.equals("textarea")) {
        tb.tokeniser.ignoreLeadingLf();
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
        return true;
    } else if (name.equals("xmp")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.reconstructFormattingElements();
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
        return true;
    } else if (name.equals("iframe")) {
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
        return true;
    } else if (name.equals("noembed")) {
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
        return true;
    } else if (name.equals("noscript")) {
        tb.reconstructFormattingElements();
        tb.startNoscript(startTag);
        return true;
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
        return true;
    } else if (name.equals("math")) {
        tb.reconstructFormattingElements();
        tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
        return true;
    } else if (name.equals("svg")) {
        tb.reconstructFormattingElements();
        tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
        return true;
    } else {
        return inBodyStartTagDefault(startTag, tb);
    }
}

private boolean inBodyStartTagDefault(Token.StartTag startTag, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    return true;
}

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();
    if (name.equals("template")) {
        tb.process(t, InHead);
        return true;
    } else if (name.equals("sarcasm")) { // *sigh*
    } else if (name.equals("span")) {
        // same as final fall through, but saves short circuit
        return anyOtherEndTag(t, tb);
    } else if (name.equals("li")) {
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
    } else if (name.equals("body")) {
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
    } else if (name.equals("html")) {
        if (!tb.onStack("body")) {
            tb.error(this);
            return false; // ignore
        } else {
            if (tb.onStackNot(InBodyEndOtherErrors))
                tb.error(this);
            tb.transition(AfterBody);
            return tb.process(t); // re-process
        }
    } else if (name.equals("form")) {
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
    } else if (name.equals("p")) {
        if (!tb.inButtonScope(name)) {
            tb.error(this);
            tb.processStartTag(name); // if no p to close, creates an empty <p></p>
            return