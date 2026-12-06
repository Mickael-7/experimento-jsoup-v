// Move the processing of the token to a private method
private boolean processToken(Token t, HtmlTreeBuilder tb) {
    if (t.isWhitespace()) {
        tb.insertCharacterNode(t.asCharacter());
        return true;
    }
    if (t.isComment()) {
        tb.insertCommentNode(t.asComment());
        return true;
    }
    if (t.isDoctype()) {
        tb.error(this);
        return false;
    }
    if (t.isStartTag()) {
        return processStartTag(t, tb);
    }
    if (t.isEndTag()) {
        return processEndTag(t, tb);
    }
    if (t.isEOF()) {
        return processEof(t, tb);
    }
    return true;
}

// Process a start tag
private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();
    switch (name) {
        case "html":
            return InBody.process(t, tb);
        case "body":
            tb.insertElementFor(startTag);
            tb.framesetOk(false);
            tb.transition(InBody);
            return true;
        case "frameset":
            tb.insertElementFor(startTag);
            tb.transition(InFrameset);
            return true;
        default:
            return processStartTagDefault(t, tb);
    }
}

// Process a start tag by default
private boolean processStartTagDefault(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag = t.asStartTag();
    String name = startTag.normalName();
    if (inSorted(name, InBodyStartToHead)) {
        tb.process(t, InHead);
        return true;
    }
    if (name.equals("template")) {
        tb.process(t, InHead);
        return true;
    }
    if (inSorted(name, InTableToHead)) {
        return tb.process(t, InHead);
    }
    if (name.equals("col")) {
        tb.pushTemplateMode(InColumnGroup);
        tb.transition(InColumnGroup);
        return true;
    }
    if (name.equals("tr")) {
        tb.pushTemplateMode(InTableBody);
        tb.transition(InTableBody);
        return true;
    }
    if (name.equals("td") || name.equals("th")) {
        tb.pushTemplateMode(InRow);
        tb.transition(InRow);
        return true;
    }
    if (inSorted(name, InCellNames)) {
        tb.clearStackToTableRowContext();
        tb.insertElementFor(startTag);
        tb.transition(InCell);
        tb.insertMarkerToFormattingElements();
        return true;
    }
    if (inSorted(name, InTemplateToTable)) {
        tb.popTemplateMode();
        tb.pushTemplateMode(InTable);
        tb.transition(InTable);
        return true;
    }
    if (inSorted(name, InTableAddBody)) {
        tb.clearStackToTableBodyContext();
        tb.processStartTag("tbody");
        return true;
    }
    if (inSorted(name, InTemplateToHead)) {
        return tb.process(t, InHead);
    }
    if (inSorted(name, InTemplateToTable)) {
        tb.popTemplateMode();
        tb.pushTemplateMode(InTable);
        tb.transition(InTable);
        return true;
    }
    if (name.equals("colgroup")) {
        tb.clearStackToTableContext();
        tb.insertElementFor(startTag);
        tb.transition(InColumnGroup);
        return true;
    }
    if (name.equals("table")) {
        tb.error(this);
        return false;
    }
    if (name.equals("tbody") || name.equals("tfoot") || name.equals("thead")) {
        tb.clearStackToTableBodyContext();
        tb.processStartTag(name);
        return true;
    }
    if (name.equals("template")) {
        tb.process(t, InHead);
        return true;
    }
    if (name.equals("img")) {
        tb.insertElementFor(startTag);
        return true;
    }
    if (name.equals("input")) {
        if (startTag.hasAttributes() && equalsIgnoreAsciiCase(startTag.attributes.get("type"), "hidden")) {
            tb.insertEmptyElementFor(startTag);
            return true;
        }
        tb.insertFormElement(startTag, false);
        return true;
    }
    if (name.equals("form")) {
        tb.error(this);
        return false;
    }
    if (name.equals("script")) {
        tb.insertForeignElementFor(startTag, Parser.NamespaceScript);
        return true;
    }
    if (name.equals("style")) {
        tb.insertForeignElementFor(startTag, Parser.NamespaceStyle);
        return true;
    }
    if (name.equals("math")) {
        tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
        return true;
    }
    if (name.equals("svg")) {
        tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
        return true;
    }
    if (name.equals("foreignobject")) {
        tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
        return true;
    }
    if (name.equals("noscript")) {
        tb.startNoscript(startTag);
        return true;
    }
    if (name.equals("embed")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (name.equals("object")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (name.equals("iframe")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (name.equals("param")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (name.equals("track")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (inSorted(name, InBodyStartPClosers)) {
        tb.insertElementFor(startTag);
        return true;
    }
    if (inSorted(name, InBodyStartApplets)) {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
        tb.insertMarkerToFormattingElements();
        tb.framesetOk(false);
        return true;
    }
    if (name.equals("applet")) {
        tb.error(this);
        return false;
    }
    if (name.equals("marquee")) {
        tb.error(this);
        return false;
    }
    if (inSorted(name, InBodyStartMedia)) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (name.equals("source")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (name.equals("source")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (name.equals("track")) {
        tb.insertEmptyElementFor(startTag);
        return true;
    }
    if (inSorted(name, InBodyStartDrop)) {
        tb.error(this);
        return false;
    }
    tb.insertElementFor(startTag);
    return true;
}

// Process an end tag
private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
    Token.EndTag endTag = t.asEndTag();
    String name = endTag.normalName();
    switch (name) {
        case "template":
            tb.process(t, InHead);
            return true;
        case "table":
            tb.popStackToClose("table");
            tb.resetInsertionMode();
            return true;
        case "colgroup":
            if (!tb.currentElementIs("colgroup")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(InTable);
            }
            return true;
        case "col":
            if (!tb.currentElementIs("col")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(InColumnGroup);
            }
            return true;
        case "tr":
            tb.popStackToClose("tr");
            tb.transition(InTableBody);
            return true;
        case "tbody":
            if (!tb.currentElementIs("tbody")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(InTableBody);
            }
            return true;
        case "tfoot":
            if (!tb.currentElementIs("tfoot")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(InTableBody);
            }
            return true;
        case "thead":
            if (!tb.currentElementIs("thead")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(InTableBody);
            }
            return true;
        case "html":
            if (!tb.currentElementIs("html")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(AfterBody);
            }
            return true;
        case "body":
            if (!tb.currentElementIs("body")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(AfterBody);
            }
            return true;
        case "frameset":
            if (!tb.currentElementIs("frameset")) {
                tb.error(this);
                return false;
            } else {
                tb.pop();
                tb.transition(AfterFrameset);
            }
            return true;
        case "noscript":
            tb.pop();
            return true;
        case "script":
            tb.pop();
            return true;
        case "style":
            tb.pop();
            return true;
        case "math":
            tb.pop();
            return true;
        case "svg":
            tb.pop();
            return true;
        case "foreignobject":
            tb.pop();
            return true;
        case "object":
            tb.pop();
            return true;