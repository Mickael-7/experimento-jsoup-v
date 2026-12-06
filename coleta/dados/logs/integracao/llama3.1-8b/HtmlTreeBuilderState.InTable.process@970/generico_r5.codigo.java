private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.type == Token.TokenType.Character) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
            return true;
        } else if (tb.state() == InTable) {
            tb.markInsertionMode();
            tb.transition(InTableText);
            return tb.process(t);
        } else {
            tb.error(tb.state());
            tb.insertCharacterNode(t.asCharacter());
        }
    } else if (t.type == Token.TokenType.Comment) {
        tb.insertCommentNode(t.asComment());
    } else if (t.type == Token.TokenType.Doctype) {
        tb.error(tb.state());
        return false;
    } else if (t.type == Token.TokenType.StartTag) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        if (tb.state() == BeforeHtml) {
            if (name.equals("html")) {
                tb.transition(BeforeHead);
            } else {
                tb.error(tb.state());
                tb.transition(BeforeHtml);
                return tb.process(t);
            }
        } else if (tb.state() == BeforeHead) {
            if (name.equals("html")) {
                return tb.process(t, InBody);
            } else if (name.equals("head")) {
                tb.setHeadElement(tb.insertElementFor(startTag));
                tb.transition(InHead);
            } else {
                tb.error(tb.state());
                tb.transition(BeforeHead);
                return tb.process(t);
            }
        } else if (tb.state() == InHead) {
            if (name.equals("html")) {
                return InBody.process(t, tb);
            } else if (name.equals("head")) {
                tb.error(tb.state());
                return false;
            } else if (inSorted(name, InHeadEmpty)) {
                tb.insertEmptyElementFor(startTag);
            } else if (name.equals("title")) {
                HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
            } else if (inSorted(name, InHeadRaw)) {
                HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
            } else if (name.equals("noscript")) {
                tb.startNoscript(startTag);
            } else if (name.equals("script")) {
                HandleTextState(startTag, tb, TokeniserState.ScriptData);
            } else if (name.equals("template")) {
                tb.insertElementFor(startTag);
                tb.insertMarkerToFormattingElements();
                tb.framesetOk(false);
                tb.transition(InTemplate);
                tb.pushTemplateMode(InTemplate);
            } else {
                tb.error(tb.state());
                tb.transition(InHead);
                return tb.process(t);
            }
        } else if (tb.state() == AfterHead) {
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
                tb.error(tb.state());
                tb.processStartTag("html");
                tb.transition(BeforeHead);
                return tb.process(t);
            } else {
                tb.error(tb.state());
                tb.transition(AfterHead);
                return tb.process(t);
            }
        } else if (tb.state() == InBody) {
            if (isHtmlEl(startTag)) {
                return tb.process(t, InHead);
            } else {
                switch (name) {
                    case "a":
                        if (tb.getActiveFormattingElement("a") != null) {
                            tb.error(tb.state());
                            tb.processEndTag("a");
                            tb.removeFromActiveFormattingElements(tb.getFromStack("a"));
                            tb.removeFromStack(tb.getFromStack("a"));
                        }
                        tb.reconstructFormattingElements();
                        tb.insertElementFor(startTag);
                        tb.pushActiveFormattingElements(tb.getFromStack("a"));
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
                        tb.error(tb.state());
                        if (tb.onStack("template")) return false; // ignore
                        // otherwise, merge attributes onto real html (if present)
                        stack = tb.getStack();
                        if (stack.size() > 0) {
                            Element html = tb.getStack().get(0);
                            mergeAttributes(startTag, html);
                        }
                        break;
                    case "body":
                        tb.error(tb.state());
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
                        tb.error(tb.state());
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
                            tb.error(tb.state());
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
                        tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
                        break;
                    case "button":
                        if (tb.inButtonScope("button")) {
                            // close and reprocess
                            tb.error(tb.state());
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
                            tb.error(tb.state());
                            tb.processEndTag("nobr");
                            tb.reconstructFormattingElements();
                        }
                        tb.insertElementFor(startTag);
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
                            tb.error(tb.state());
                            return false;
                        }
                        if (tb.inScope("select")) {
                            tb.error(tb.state());
                            tb.popStackToClose("select");
                        }
                        tb.reconstructFormattingElements();
                        tb.insertEmptyElementFor(startTag);
                        if (!equalsIgnoreAsciiCase(tb.getFromStack("input").attr("type"), "hidden"))
                            tb.framesetOk(false);
                        break;
                    case "hr":
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        if (tb.inScope("select")) {
                            tb.generateImpliedEndTags();
                            if (tb.inScope("option") || tb.inScope("optgroup"))
                                tb.error(tb.state());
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
                        HandleTextState(startTag, tb, tb.tagFor(startTag