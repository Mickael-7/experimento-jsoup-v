private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    if (isEndTag(t) && t.asEndTag().normalName().equals("template")) {
        tb.process(t, InHead);
        return true;
    }

    if (isEndTag(t) && !isHtmlTag(t)) {
        String name = t.asEndTag().normalName();
        if (inSorted(name, Constants.InBodyEndClosers)) {
            if (!isInScope(tb, name)) {
                tb.error(this);
                return false;
            }
            tb.generateImpliedEndTags(name);
            if (!isCurrentElement(tb, name)) tb.error(this);
            tb.popStackToClose(name);
        } else if (inSorted(name, Constants.InBodyEndOtherErrors)) {
            return processOtherEndTag(t, tb);
        } else if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
            return processAdoptionTag(t, tb);
        } else {
            tb.error(this);
            return false;
        }
    }

    if (isEndTag(t) && isHtmlTag(t)) {
        if (!isInScope(tb, "html")) {
            tb.error(this);
            return false;
        }
        if (!isOnStackNot(tb, Constants.InBodyEndOtherErrors)) {
            tb.error(this);
        }
        if (!isCurrentElement(tb, "html")) {
            tb.error(this);
        }
        tb.transition(AfterBody);
        return tb.process(t);
    }

    return true;
}

private boolean processOtherEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName();
    if (inSorted(name, Constants.InBodyEndClosers)) {
        if (!isInScope(tb, name)) {
            tb.error(this);
            return false;
        }
        tb.generateImpliedEndTags(name);
        if (!isCurrentElement(tb, name)) tb.error(this);
        tb.popStackToClose(name);
    } else {
        tb.error(this);
        return false;
    }
    return true;
}

private boolean processAdoptionTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName();
    if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
        if (isInScope(tb, name)) {
            tb.generateImpliedEndTags(name);
            if (!isCurrentElement(tb, name)) tb.error(this);
            tb.popStackToClose(name);
        } else {
            tb.error(this);
            return false;
        }
    } else {
        tb.error(this);
        return false;
    }
    return true;
}

private boolean isEndTag(Token t) {
    return t.type == Token.TokenType.EndTag;
}

private boolean isHtmlTag(Token t) {
    return t.asEndTag().normalName().equals("html");
}

private boolean isInScope(HtmlTreeBuilder tb, String name) {
    return tb.inScope(name);
}

private boolean isCurrentElement(HtmlTreeBuilder tb, String name) {
    return tb.currentElementIs(name);
}

private boolean isOnStackNot(HtmlTreeBuilder tb, String[] names) {
    for (String name : names) {
        if (tb.onStack(name)) {
            return false;
        }
    }
    return true;
}