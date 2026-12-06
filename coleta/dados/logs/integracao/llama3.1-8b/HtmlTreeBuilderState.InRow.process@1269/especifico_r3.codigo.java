enum HtmlTreeBuilderState {
    // ...

    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInBody(t, tb);
        }
    },
    // ...

    private boolean processInBody(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                return processCharacter(t, tb);
            case Comment:
                return processComment(t, tb);
            case Doctype:
                return processDoctype(t, tb);
            case StartTag:
                return processStartTag(t, tb);
            case EndTag:
                return processEndTag(t, tb);
            case EOF:
                return processEOF(t, tb);
            default:
                Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
        }
    }

    private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
        Token.Character c = t.asCharacter();
        c.normalizeNulls(false);
        if (!c.getData().isEmpty()) {
            boolean disableFrameset = tb.framesetOk() && !isWhitespace(c);
            tb.reconstructFormattingElements();
            tb.insertCharacterNode(c);
            if (disableFrameset) tb.framesetOk(false);
        }
        return true;
    }

    private boolean processComment(Token t, HtmlTreeBuilder tb) {
        tb.insertCommentNode(t.asComment());
        return true;
    }

    private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        return false;
    }

    private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        return startTagProcess(name, startTag, tb);
    }

    private boolean startTagProcess(String name, Token.StartTag startTag, HtmlTreeBuilder tb) {
        if (inSorted(name, InBodyStartToHead)) {
            return processInHead(startTag, tb);
        } else if (inSorted(name, InBodyStartPClosers)) {
            return processPclosers(startTag, tb);
        } else if (inSorted(name, InBodyStartApplets)) {
            return processApplets(startTag, tb);
        } else if (inSorted(name, InBodyStartMedia)) {
            return processMedia(startTag, tb);
        } else if (inSorted(name, InBodyStartDrop)) {
            return false;
        } else {
            return processDefaultStartTag(startTag, tb);
        }
    }

    private boolean processInHead(Token.StartTag startTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processPclosers(Token.StartTag startTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processApplets(Token.StartTag startTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processMedia(Token.StartTag startTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processDefaultStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
        Token.EndTag endTag = t.asEndTag();
        String name = endTag.normalName();
        return endTagProcess(name, endTag, tb);
    }

    private boolean endTagProcess(String name, Token.EndTag endTag, HtmlTreeBuilder tb) {
        if (inSorted(name, InBodyEndClosers)) {
            return processClosers(name, endTag, tb);
        } else if (inSorted(name, InBodyEndOtherErrors)) {
            return processOtherErrors(name, endTag, tb);
        } else if (inSorted(name, InBodyEndAdoptionFormatters)) {
            return processAdoptionFormatters(name, endTag, tb);
        } else {
            return processDefaultEndTag(name, endTag, tb);
        }
    }

    private boolean processClosers(String name, Token.EndTag endTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processOtherErrors(String name, Token.EndTag endTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processAdoptionFormatters(String name, Token.EndTag endTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processDefaultEndTag(String name, Token.EndTag endTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processEOF(Token t, HtmlTreeBuilder tb) {
        if (tb.templateModeSize() > 0)
            return tb.process(t, InTemplate);
        if (tb.onStackNot(InBodyEndOtherErrors))
            tb.error(this);
        // stop parsing
        return true;
    }
}