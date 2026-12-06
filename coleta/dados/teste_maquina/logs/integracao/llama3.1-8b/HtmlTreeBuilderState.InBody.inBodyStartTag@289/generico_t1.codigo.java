private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    if (!t.isStartTag()) {
        return false;
    }

    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack = tb.getStack();
    final Element currentElement = tb.currentElement();

    // Check if current element is 'a' and it's already active in the stack
    if (name.equals("a") && tb.getActiveFormattingElement("a") != null) {
        tb.error(this);
        tb.processEndTag("a");
        tb.removeFromActiveFormattingElements(tb.getActiveFormattingElement("a"));
        tb.removeFromStack(tb.getActiveFormattingElement("a"));
    }

    // Check if current element is 'span' and push it to the stack
    if (name.equals("span")) {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        tb.pushActiveFormattingElements(tb.currentElement());
    }

    // Check if current element is 'li' and close any 'p' element
    if (name.equals("li")) {
        tb.framesetOk(false);
        stack = tb.getStack();
        for (int i = stack.size() - 1; i > 0; i--) {
            final Element element = stack.get(i);
            if (element.nameIs("li")) {
                tb.processEndTag("li");
                break;
            } else if (isSpecial(element) && !inSorted(element.normalName(), Constants.InBodyStartLiBreakers)) {
                break;
            }
        }
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
    }

    // Check if current element is 'html' and merge attributes
    if (name.equals("html")) {
        tb.error(this);
        if (tb.onStack("template")) {
            return false; // ignore
        }
        // otherwise, merge attributes onto real html (if present)
        stack = tb.getStack();
        if (stack.size() > 0) {
            final Element html = tb.getStack().get(0);
            mergeAttributes(startTag, html);
        }
    }

    // Check if current element is 'body' and merge attributes
    if (name.equals("body")) {
        tb.error(this);
        stack = tb.getStack();
        if (stack.size() < 2 || !stack.get(1).nameIs("body") || tb.onStack("template")) {
            return false; // ignore
        } else {
            tb.framesetOk(false);
            // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
            final Element body = tb.getFromStack("body");
            if (body != null) {
                mergeAttributes(startTag, body);
            }
        }
    }

    // Check if current element is 'frameset' and pop up to html element
    if (name.equals("frameset")) {
        tb.error(this);
        stack = tb.getStack();
        if (stack.size() < 2 || !stack.get(1).nameIs("body")) {
            return false; // ignore
        } else if (!tb.framesetOk()) {
            return false; // ignore frameset
        } else {
            final Element second = stack.get(1);
            if (second.parent() != null) {
                second.remove();
            }
            // pop up to html element
            while (stack.size() > 1) {
                stack.remove(stack.size() - 1);
            }
            tb.insertElementFor(startTag);
            tb.transition(InFrameset);
        }
    }

    // Check if current element is 'form' and insert it to the stack
    if (name.equals("form")) {
        if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
            tb.error(this);
            return false;
        }
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertFormElement(startTag, true);
    }

    // Check if current element is 'plaintext' and insert it to the stack
    if (name.equals("plaintext")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
    }

    // Check if current element is 'button' and push it to the stack
    if (name.equals("button")) {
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
    }

    // Check if current element is 'nobr' and push it to the stack
    if (name.equals("nobr")) {
        tb.reconstructFormattingElements();
        if (tb.inScope("nobr")) {
            tb.error(this);
            tb.processEndTag("nobr");
            tb.reconstructFormattingElements();
        }
        tb.insertElementFor(startTag);
        tb.pushActiveFormattingElements(tb.currentElement());
    }

    // Check if current element is 'table' and push it to the stack
    if (name.equals("table")) {
        if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
        tb.transition(InTable);
    }

    // Check if current element is 'input' and insert it to the stack
    if (name.equals("input")) {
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
        if (!equalsIgnoreAsciiCase(tb.currentElement().attr("type"), "hidden")) {
            tb.framesetOk(false);
        }
    }

    // Check if current element is 'hr' and push it to the stack
    if (name.equals("hr")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        if (tb.inScope("select")) {
            tb.generateImpliedEndTags();
            if (tb.inScope("option") || tb.inScope("optgroup")) {
                tb.error(this);
            }
        }
        tb.insertEmptyElementFor(startTag);
        tb.framesetOk(false);
    }

    // Check if current element is 'image' and push it to the stack
    if (name.equals("image")) {
        if (tb.getFromStack("svg") == null) {
            return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
        } else {
            tb.insertElementFor(startTag);
        }
    }

    // Check if current element is 'textarea' and push it to the stack
    if (name.equals("textarea")) {
        tb.tokeniser.ignoreLeadingLf();
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    }

    // Check if current element is 'xmp' and push it to the stack
    if (name.equals("xmp")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.reconstructFormattingElements();
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    }

    // Check if current element is 'iframe' and push it to the stack
    if (name.equals("iframe")) {
        tb.framesetOk(false);
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    }

    // Check if current element is 'noembed' and push it to the stack
    if (name.equals("noembed")) {
        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
    }

    // Check if current element is 'noscript' and push it to the stack
    if (name.equals("noscript")) {
        tb.reconstructFormattingElements();
        tb.startNoscript(startTag);
    }

    // Check if current element is 'select' and push it to the stack
    if (name.equals("select")) {
        if (tb.fragmentContextIs("select")) {
            tb.error(this);
            return false;
        }
        if (tb.inScope("select")) {
            tb.error(this);
            tb.popStackToClose("select");
        }
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        tb.framesetOk(false);
    }

    // Check if current element is 'math' and push it to the stack
    if (name.equals("math")) {
        tb.reconstructFormattingElements();
        tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
    }

    // Check if current element is 'svg' and push it to the stack
    if (name.equals("svg")) {
        tb.reconstructFormattingElements();
        tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
    }

    // Check if current element is 'h1' to 'h6' and push it to the stack
    if (name.equals("h1") || name.equals("h2") || name.equals("h3") || name.equals("h4") || name.equals("h5") || name.equals("h6")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
            tb.error(this);
            tb.pop();
        }
        tb.insertElementFor(startTag);
    }

    // Check if current element is 'pre' or 'listing' and push it to the stack
    if (name.equals("pre") || name.equals("listing")) {
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
        tb.tokeniser.ignoreLeadingLf();
        tb.framesetOk(false);
    }

    // Check if current element is 'dd' or 'dt' and push it to the stack
    if (name.equals("dd") || name.equals("dt")) {
        tb.framesetOk(false);
        stack = tb.getStack();
        final int bottom = stack.size() - 1;
        final int upper = bottom >= Constants.MaxStackScan ? bottom - Constants.MaxStackScan : 0;
        for (int i = bottom; i >= upper; i--) {
            final Element element = stack.get(i);
            if (inSorted(element.normalName(), Constants.DdDt)) {
                tb.processEndTag(element.normalName());
                break;
            } else if (isSpecial(element) && !inSorted(element.normalName(), Constants.InBodyStartLiBreakers)) {
                break;
            }
        }
        if (tb.inButtonScope("p")) {
            tb.processEndTag("p");
        }
        tb.insertElementFor(startTag);
    }

    // Check if current element is 'option' and push it to the stack
    if (name.equals("option")) {
        if (tb.inScope("select")) {
            tb.generateImpliedEndTags("optgroup");
            if (tb.inScope("option")) {
                tb.error(this);
            }
        } else if (tb.currentElementIs("option")) {
            tb.processEndTag("option");
        }
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    }

    // Check if current element is 'optgroup' and push it to the stack
    if (name.equals("optgroup")) {
        if (tb.inScope("select")) {
            tb.generateImpliedEndTags();
            if (tb.inScope("option") || tb.inScope("optgroup")) {
                tb.error(this);
            }
        } else if (tb.currentElementIs("option")) {
            tb.processEndTag("option");
        }
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    }

    // Check if current element is 'rb', 'rtc', 'rp', or 'rt' and push it to the stack
    if (name.equals("rb") || name.equals("rtc") || name.equals("rp") || name.equals("rt")) {
        if (tb.inScope("ruby")) {
            tb.generateImpliedEndTags();
            if (!tb.currentElementIs("ruby")) {
                tb.error(this);
            }
        }
        tb.insertElementFor(startTag);
    }

    // Check if current element is 'area', 'br', 'embed', 'img', 'keygen', or 'wbr' and push it to the stack
    if (name.equals("area") || name.equals("br") || name.equals("embed") || name.equals("img") || name.equals("keygen") || name.equals("wbr")) {
        tb.reconstructFormattingElements();
        tb.insertEmptyElementFor(startTag);
        tb.framesetOk(false);
    }

    // Check if current element is 'b', 'big', 'code', 'em', 'font', 'i', 's', 'small', 'strike', 'strong', 'tt', or 'u' and push it to the stack
    if (name.equals("b") || name.equals("big") || name.equals("code") || name.equals("em") || name.equals("font") || name.equals("i") || name.equals("s") || name.equals("small") || name.equals("strike") || name.equals("strong") || name.equals("tt") || name.equals("u")) {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        tb.pushActiveFormattingElements(tb.currentElement());
    }

    // Check if current element is not in any of the above cases and push it to the stack
    if (!inSorted(name, Constants.InBodyStartToHead)) {
        Tag tag = tb.tagFor(startTag);
        TokeniserState textState = tag.textState();
        if (textState != null) {
            HandleTextState(startTag, tb, textState);
        } else if (inSorted(name, Constants.InBodyStartPClosers)) {
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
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