private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    String name = startTag.normalName();

    if (name.equals("html")) {
        tb.error(this);
        if (tb.onStack("template")) return false; // ignore
        // otherwise, merge attributes onto real html (if present)
        tb.mergeAttributes(startTag, tb.getFromStack("html"));
    } else if (name.equals("body")) {
        tb.error(this);
        if (tb.onStackNot(InBodyEndOtherErrors)) tb.error(this);
        tb.framesetOk(false);
        // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
        Element body = tb.getFromStack("body");
        if (body != null) tb.mergeAttributes(startTag, body);
    } else if (name.equals("frameset")) {
        tb.error(this);
        if (!tb.framesetOk()) {
            return false; // ignore frameset
        } else {
            Element second = tb.getFromStack("body");
            if (second != null && second.parent() != null)
                second.remove();
            // pop up to html element
            while (tb.getStack().size() > 1)
                tb.getStack().remove(tb.getStack().size() - 1);
            tb.insertElementFor(startTag);
            tb.transition(InFrameset);
        }
    } else if (inSorted(name, InBodyStartToHead)) {
        return tb.process(t, InHead);
    } else if (name.equals("head")) {
        tb.error(this);
        return false;
    } else if (name.equals("template")) {
        tb.insertElementFor(startTag);
        tb.insertMarkerToFormattingElements();
        tb.framesetOk(false);
        tb.transition(InTemplate);
        tb.pushTemplateMode(InTemplate);
    } else {
        return anythingElse(startTag, tb);
    }
    return true;
}

private boolean processEndTag(String name, HtmlTreeBuilder tb) {
    if (name.equals("template")) {
        tb.process(t, InHead);
    } else if (inSorted(name, InBodyEndClosers)) {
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
    } else if (inSorted(name, InCellNames)) { // td, th
        if (!tb.inTableScope(name)) {
            tb.error(this);
            tb.transition(InRow); // might not be in scope if empty: <td /> and processing fake end tag
            return false;
        }
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs(name))
            tb.error(this);
        tb.popStackToClose(name);
        tb.clearFormattingElementsToLastMarker();
        tb.transition(InRow);
    } else if (inSorted(name, InCellTable)) {
        if (!tb.inTableScope(name)) {
            tb.error(this);
            return false;
        }
        closeCell(tb);
        return tb.process(t);
    } else {
        return anythingElse(name, tb);
    }
    return true;
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    tb.processWithFosterInserts(t);
    return true;
}

private void closeCell(HtmlTreeBuilder tb) {
    if (tb.inTableScope("td"))
        tb.processEndTag("td");
    else
        tb.processEndTag("th"); // only here if th or td in scope
}

private boolean anythingElse(String name, HtmlTreeBuilder tb) {
    return tb.process(t, InBody);
}

private boolean process(Token t, HtmlTreeBuilder tb) {
    Token.StartTag startTag;
    Token.EndTag endTag;

    switch (t.type) {
        case Character:
            Token.Character c = t.asCharacter();
            c.normalizeNulls(false);
            if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
            break;
        case Comment:
            tb.insertCommentNode(t.asComment());
            break;
        case Doctype:
            tb.error(this);
            break;
        case StartTag:
            startTag = t.asStartTag();
            processStartTag(startTag, tb);
            break;
        case EndTag:
            endTag = t.asEndTag();
            processEndTag(endTag.normalName, tb);
            break;
        case EOF:
            if (tb.templateModeSize() > 0)
                return tb.process(t, InTemplate);
            if (tb.onStackNot(InBodyEndOtherErrors))
                tb.error(this);
            // stop parsing
            break;
        default:
            Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
    }
    return true;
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

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processEndTag(String name, HtmlTreeBuilder tb) {
    // ...
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    // ...
}

private boolean anythingElse(String name, HtmlTreeBuilder tb) {
    // ...
}