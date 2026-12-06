private boolean processCharacter(Token.Character c, HtmlTreeBuilder tb) {
    c.normalizeNulls(false);
    if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
    return true;
}

private boolean processComment(Token.Comment c, HtmlTreeBuilder tb) {
    tb.insertCommentNode(c);
    return true;
}

private boolean processDoctype(Token.Doctype d, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    final String name = startTag.normalName();
    switch (name) {
        case "a":
            if (tb.getActiveFormattingElement("a") != null) {
                tb.error(this);
                tb.processEndTag("a");
                tb.removeFromActiveFormattingElements(tb.getActiveFormattingElement("a"));
            }
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(tb.getActiveFormattingElement("a"));
            break;
        case "span":
            tb.reconstructFormattingElements();
            tb.insertElementFor(startTag);
            break;
        case "html":
            tb.error(this);
            if (tb.onStack("template")) return false; // ignore
            // otherwise, merge attributes onto real html (if present)
            Element html = tb.getFromStack("html");
            if (html != null) mergeAttributes(startTag, html);
            break;
        case "body":
            tb.error(this);
            if (tb.onStack("template")) return false; // ignore
            // otherwise, merge attributes onto real body (if present)
            Element body = tb.getFromStack("body");
            if (body != null) mergeAttributes(startTag, body);
            break;
        // ... (continua para os outros casos)
    }
    return true;
}

private boolean processEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    final String name = endTag.normalName();
    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        case "sarcasm": // *sigh*
        case "span":
            // ... (continua para os outros casos)
    }
    return true;
}

private boolean processTableBody(Token t, HtmlTreeBuilder tb) {
    final String name;

    switch (t.type) {
        case StartTag:
            Token.StartTag startTag = t.asStartTag();
            name = startTag.normalName();
            if (inSorted(name, InCellNames)) { // td, th
                tb.clearStackToTableRowContext();
                tb.insertElementFor(startTag);
                tb.transition(InCell);
                tb.insertMarkerToFormattingElements();
            } else if (inSorted(name, InRowMissing)) { // "caption", "col", "colgroup", "tbody", "tfoot", "thead", "tr"
                if (!tb.inTableScope("tr")) {
                    tb.error(this);
                    return false;
                }
                tb.clearStackToTableRowContext();
                tb.pop(); // tr
                tb.transition(InTableBody);
                return tb.process(t);
            } else {
                return anythingElse(t, tb);
            }
            break;
        case EndTag:
            Token.EndTag endTag = t.asEndTag();
            name = endTag.normalName();
            if (inSorted(name, InTableEndIgnore)) {
                if (!tb.inTableScope(name)) {
                    tb.error(this);
                    return false;
                } else {
                    tb.clearStackToTableBodyContext();
                    tb.pop();
                    tb.transition(InTable);
                }
            } else if (name.equals("table")) {
                return exitTableBody(t, tb);
            } else if (inSorted(name, InTableBodyEndIgnore)) {
                tb.error(this);
                return false;
            } else {
                return anythingElse(t, tb);
            }
            break;
        default:
            return anythingElse(t, tb);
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

private boolean processStartTagInTemplate(Token.StartTag startTag, HtmlTreeBuilder tb) {
    final String name = startTag.normalName();
    if (inSorted(name, InTemplateToHead))
        tb.process(t, InHead);
    else if (inSorted(name, InTemplateToTable)) {
        tb.popTemplateMode();
        tb.pushTemplateMode(InTable);
        tb.transition(InTable);
        return tb.process(t);
    } else if (name.equals("col")) {
        tb.popTemplateMode();
        tb.pushTemplateMode(InColumnGroup);
        tb.transition(InColumnGroup);
        return tb.process(t);
    } else if (name.equals("tr")) {
        tb.popTemplateMode();
        tb.pushTemplateMode(InTableBody);
        tb.transition(InTableBody);
        return tb.process(t);
    } else if (name.equals("td") || name.equals("th")) {
        tb.popTemplateMode();
        tb.pushTemplateMode(InRow);
        tb.transition(InRow);
        return tb.process(t);
    } else {
        tb.popTemplateMode();
        tb.pushTemplateMode(InBody);
        tb.transition(InBody);
        return tb.process(t);
    }
    return true;
}

// ...

public boolean process(Token t, HtmlTreeBuilder tb) {
    switch (t.type) {
        case Character:
            return processCharacter(t.asCharacter(), tb);
        case Comment:
            return processComment(t.asComment(), tb);
        case Doctype:
            return processDoctype(t.asDoctype(), tb);
        case StartTag:
            return processStartTag(t.asStartTag(), tb);
        case EndTag:
            return processEndTag(t.asEndTag(), tb);
        case StartTagInTemplate:
            return processStartTagInTemplate(t.asStartTagInTemplate(), tb);
        case TableBody:
            return processTableBody(t, tb);
        case FramesetCharacters:
            return processFramesetCharacters(t.asFramesetCharacters(), tb, this);
        case EOF:
            return true;
        default:
            Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
    }
    return true;
}