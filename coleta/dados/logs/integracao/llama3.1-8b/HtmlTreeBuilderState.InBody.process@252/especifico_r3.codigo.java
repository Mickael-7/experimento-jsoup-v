// Extrair Função: inBodyStartTag
private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    switch (name) {
        case "a":
            // ...
        case "span":
            // ...
        case "li":
            // ...
        case "html":
            // ...
        case "body":
            // ...
        case "form":
            // ...
        case "plaintext":
            // ...
        case "button":
            // ...
        case "nobr":
            // ...
        case "table":
            // ...
        case "input":
            // ...
        case "hr":
            // ...
        case "image":
            // ...
        case "textarea":
            // ...
        case "xmp":
            // ...
        case "iframe":
            // ...
        case "noembed":
            // ...
        case "noscript":
            // ...
        case "select":
            // ...
        case "math":
            // ...
        case "svg":
            // ...
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            // ...
        case "pre":
        case "listing":
            // ...
        case "dd":
        case "dt":
            // ...
        case "option":
            // ...
        case "optgroup":
            // ...
        case "rb":
        case "rtc":
            // ...
        case "rp":
        case "rt":
            // ...
        case "area":
        case "br":
        case "embed":
        case "keygen":
        case "wbr":
            // ...
        case "b":
        case "big":
        case "code":
        case "em":
        case "font":
        case "i":
        case "s":
        case "small":
        case "strike":
        case "strong":
        case "tt":
        case "u":
            // ...
        default:
            if (inSorted(name, Constants.InBodyStartToHead))
                return tb.process(t, InHead);
            Tag tag = tb.tagFor(startTag);
            TokeniserState textState = tag.textState();
            if (textState != null) {
                HandleTextState(startTag, tb, textState);
            } else if (inSorted(name, Constants.InBodyStartPClosers)) {
                if (tb.inButtonScope("p")) tb.processEndTag("p");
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

// Extrair Função: inBodyEndTag
private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();

    switch (name) {
        case "template":
            tb.process(t, InHead);
            break;
        case "sarcasm": // *sigh*
        case "span":
            // ...
        case "li":
            // ...
        case "body":
            // ...
        case "html":
            // ...
        case "form":
            // ...
        case "p":
            // ...
        case "dd":
        case "dt":
            // ...
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            // ...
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

// Extrair Função: anythingElse
private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    // ...
    return true;
}

// Decompor Condicional: inBodyStartTag
private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    final ArrayList<Element> stack;
    Element el;

    if (name.equals("a")) {
        // ...
    } else if (name.equals("span")) {
        // ...
    } else if (name.equals("li")) {
        // ...
    } else if (name.equals("html")) {
        // ...
    } else if (name.equals("body")) {
        // ...
    } else if (name.equals("form")) {
        // ...
    } else if (name.equals("plaintext")) {
        // ...
    } else if (name.equals("button")) {
        // ...
    } else if (name.equals("nobr")) {
        // ...
    } else if (name.equals("table")) {
        // ...
    } else if (name.equals("input")) {
        // ...
    } else if (name.equals("hr")) {
        // ...
    } else if (name.equals("image")) {
        // ...
    } else if (name.equals("textarea")) {
        // ...
    } else if (name.equals("xmp")) {
        // ...
    } else if (name.equals("iframe")) {
        // ...
    } else if (name.equals("noembed")) {
        // ...
    } else if (name.equals("noscript")) {
        // ...
    } else if (name.equals("select")) {
        // ...
    } else if (name.equals("math")) {
        // ...
    } else if (name.equals("svg")) {
        // ...
    } else if (inSorted(name, Constants.Headings)) {
        // ...
    } else if (inSorted(name, Constants.InBodyStartPreListing)) {
        // ...
    } else if (inSorted(name, Constants.DdDt)) {
        // ...
    } else if (name.equals("option")) {
        // ...
    } else if (name.equals("optgroup")) {
        // ...
    } else if (inSorted(name, Constants.InBodyStartEmptyFormatters)) {
        // ...
    } else if (inSorted(name, Constants.InBodyStartApplets)) {
        // ...
    } else if (inSorted(name, Constants.InBodyStartMedia)) {
        // ...
    } else if (inSorted(name, Constants.InBodyStartDrop)) {
        // ...
    } else {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    }
    return true;
}

// Decompor Condicional: inBodyEndTag
private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();

    if (name.equals("template")) {
        tb.process(t, InHead);
    } else if (name.equals("sarcasm") || name.equals("span")) {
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
    } else if (name.equals("html")) {
        if (!tb.onStack("body")) {
            tb.error(this);
            return false; // ignore
        } else {
            if (tb.onStack