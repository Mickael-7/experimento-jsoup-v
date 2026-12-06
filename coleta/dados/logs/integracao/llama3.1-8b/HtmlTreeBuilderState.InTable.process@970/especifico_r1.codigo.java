private boolean handleWhitespace(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter() && StringUtil.isBlank(t.asCharacter().getData())) {
        tb.insertCharacterNode(t.asCharacter());
        return true;
    }
    return false;
}

private boolean handleDoctype(Token t, HtmlTreeBuilder tb) {
    if (t.isDoctype()) {
        tb.error(this);
        return false;
    }
    return true;
}

private boolean handleComment(Token t, HtmlTreeBuilder tb) {
    if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    }
    return false;
}

private boolean handleStartTag(Token t, HtmlTreeBuilder tb) {
    if (t.isStartTag()) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        if (name.equals("html")) {
            return InBody.process(t, tb);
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
        } else {
            return InBody.processStartTag(name, tb);
        }
    }
    return true;
}

private boolean handleEndTag(Token t, HtmlTreeBuilder tb) {
    if (t.isEndTag()) {
        String name = t.asEndTag().normalName();
        if (name.equals("template")) {
            tb.process(t, InHead);
        } else if (inSorted(name, AfterHeadBody)) {
            tb.error(this);
        } else if (inSorted(name, InBodyEndClosers)) {
            if (!tb.inTableScope(name)) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(name);
                if (!tb.currentElementIs(name))
                    tb.error(this);
                tb.popStackToClose(name);
            }
        } else {
            return InBody.processEndTag(name, tb);
        }
    }
    return true;
}

private boolean handleCharacter(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        Token.Character c = t.asCharacter();
        c.normalizeNulls(false);
        if (!c.getData().isEmpty()) {
            tb.reconstructFormattingElements();
            tb.insertCharacterNode(c);
            tb.framesetOk(false);
        }
        return true;
    }
    return false;
}

private boolean handleTextState(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        Token.Character c = t.asCharacter();
        c.normalizeNulls(false);
        if (!c.getData().isEmpty()) {
            tb.insertCharacterNode(c);
        }
        tb.transition(Text);
        return tb.process(t);
    } else if (t.isEOF()) {
        tb.error(this);
        tb.pop();
        tb.transition(tb.originalState());
        return tb.process(t);
    }
    return true;
}

private boolean handleTableStartTag(Token t, HtmlTreeBuilder tb) {
    if (t.isStartTag()) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        if (name.equals("caption")) {
            tb.clearStackToTableContext();
            tb.insertMarkerToFormattingElements();
            tb.insertElementFor(startTag);
            tb.transition(InCaption);
        } else if (name.equals("colgroup")) {
            tb.clearStackToTableContext();
            tb.insertElementFor(startTag);
            tb.transition(InColumnGroup);
        } else if (name.equals("col")) {
            tb.clearStackToTableContext();
            tb.processStartTag("colgroup");
            return tb.process(t);
        } else if (inSorted(name, InTableToBody)) {
            tb.clearStackToTableContext();
            tb.insertElementFor(startTag);
            tb.transition(InTableBody);
        } else if (name.equals("table")) {
            tb.error(this);
            if (!tb.inTableScope(name)) {
                return false;
            } else {
                tb.popStackToClose(name);
                if (!tb.resetInsertionMode()) {
                    tb.insertElementFor(startTag);
                    return true;
                }
                return tb.process(t);
            }
        } else if (inSorted(name, InTableToHead)) {
            return tb.process(t, InHead);
        } else if (name.equals("noscript")) {
            tb.startNoscript(startTag);
        } else if (name.equals("input")) {
            if (!(startTag.hasAttributes() && equalsIgnoreAsciiCase(startTag.attributes.get("type"), "hidden"))) {
                return anythingElse(t, tb);
            } else {
                tb.insertEmptyElementFor(startTag);
            }
        } else if (name.equals("form")) {
            tb.error(this);
            if (tb.getFormElement() != null && !tb.isParsingTemplateContents())
                return false;
            tb.insertFormElement(startTag, false);
        } else {
            return anythingElse(t, tb);
        }
    }
    return true;
}

private boolean handleTableEndTag(Token t, HtmlTreeBuilder tb) {
    if (t.isEndTag()) {
        String name = t.asEndTag().normalName();
        if (name.equals("table")) {
            if (!tb.inTableScope(name)) {
                tb.error(this);
                return false;
            } else {
                tb.popStackToClose(name);
                tb.resetInsertionMode();
            }
        } else if (inSorted(name, InTableEndErr)) {
            tb.error(this);
            return false;
        } else if (name.equals("template")) {
            tb.process(t, InHead);
        } else {
            return anythingElse(t, tb);
        }
    }
    return true;
}

private boolean handleForeignContent(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        Token.Character c = t.asCharacter();
        c.normalizeNulls(false);
        if (!c.getData().isEmpty()) {
            tb.insertCharacterNode(c, true);
            tb.framesetOk(false);
        }
        return true;
    } else if (t.isStartTag()) {
        Token.StartTag startTag = t.asStartTag();
        if (inSorted(startTag.normalName(), InForeignToHtml)) {
            return breakoutToHtml(t, tb);
        }
        if (startTag.normalName().equals("font") && (
            startTag.hasAttributeIgnoreCase("color")
                || startTag.hasAttributeIgnoreCase("face")
                || startTag.hasAttributeIgnoreCase("size"))) {
            return breakoutToHtml(t, tb);
        }
        tb.insertForeignElementFor(startTag, tb.currentElNs());
        tb.tokeniser.transition(tb.tagFor(startTag.tagName.value(), startTag.normalName, tb.currentElNs(), tb.settings).textState());
        return true;
    } else if (t.isEndTag()) {
        Token.EndTag endTag = t.asEndTag();
        if (endTag.normalName().equals("br") || endTag.normalName().equals("p")) {
            return breakoutToHtml(t, tb);
        }
        if (endTag.normalName().equals("script") && tb.currentElementIs("script", Parser.NamespaceSvg)) {
            tb.pop();
            return true;
        }
        ArrayList<Element> stack = tb.getStack();
        if (stack.isEmpty())
            Validate.wtf("Stack unexpectedly empty");
        int i = stack.size() - 1;
        Element el = stack.get(i);
        if (!el.nameIs(endTag.normalName))
            tb.error(this);
        while (i != 0) {
            if (el.nameIs(endTag.normalName)) {
                tb.popStackToCloseAnyNamespace(el.normalName());
                return true;
            }
            i--;
            el = stack.get(i);
            if (isHtmlEl(el)) {
                return processAsHtml(t, tb);
            }
        }
    }
    return true;
}

private boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isCharacter()) {
        return handleCharacter(t, tb);
    } else if (t.isComment()) {
        return handleComment(t, tb);
    } else if (t.isDoctype()) {
        return handleDoctype(t, tb);
    } else if (t.isStartTag()) {
        return handleStartTag(t, tb);
    } else if (t.isEndTag()) {
        return handleEndTag(t, tb);
    } else if (t.isEOF()) {
        return handleTextState(t, tb);
    } else if (t.isStartTag() && isHtmlEl(tb.currentElement())) {
        return tb.process(t, InBody);
    } else if (t.isStartTag() && tb.currentElNs().equals(Parser.NamespaceMathml)) {
        return tb.process(t, InBody);
    } else if (t.isStartTag() && tb.currentElNs().equals(Parser.NamespaceSvg)) {
        return tb.process(t, InBody);
    } else if (tb.state() == InTable) {
        return tb.process(t, InTable);
    } else if (tb.state() == InTemplate) {
        return tb.process(t, InTemplate);
    } else if