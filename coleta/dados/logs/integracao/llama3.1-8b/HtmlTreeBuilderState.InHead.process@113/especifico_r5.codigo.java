enum HtmlTreeBuilderState {
    // ...

    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processStartTag(t, tb) || processEndTag(t, tb) || processCharacter(t, tb);
        }
    },

    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processCharacter(t, tb) || processComment(t, tb) || processDoctype(t, tb) ||
                   processStartTag(t, tb) || processEndTag(t, tb) || processEOF(t, tb);
        }
    },
    // ...

    private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
        return isStartTag(t) && processStartTagImpl(t, tb);
    }

    private boolean processStartTagImpl(Token t, HtmlTreeBuilder tb) {
        switch (t.asStartTag().normalName()) {
            case "html":
                return processHtmlStartTag(t, tb);
            case "head":
                return processHeadStartTag(t, tb);
            case "body":
                return processBodyStartTag(t, tb);
            case "template":
                return processTemplateStartTag(t, tb);
            // ...
            default:
                return processDefaultStartTag(t, tb);
        }
    }

    private boolean processHtmlStartTag(Token t, HtmlTreeBuilder tb) {
        return t.asStartTag().normalName().equals("html") && processHtmlStartTagImpl(t, tb);
    }

    private boolean processHtmlStartTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processHeadStartTag(Token t, HtmlTreeBuilder tb) {
        return t.asStartTag().normalName().equals("head") && processHeadStartTagImpl(t, tb);
    }

    private boolean processHeadStartTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processBodyStartTag(Token t, HtmlTreeBuilder tb) {
        return t.asStartTag().normalName().equals("body") && processBodyStartTagImpl(t, tb);
    }

    private boolean processBodyStartTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processTemplateStartTag(Token t, HtmlTreeBuilder tb) {
        return t.asStartTag().normalName().equals("template") && processTemplateStartTagImpl(t, tb);
    }

    private boolean processTemplateStartTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    // ...

    private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
        return isEndTag(t) && processEndTagImpl(t, tb);
    }

    private boolean processEndTagImpl(Token t, HtmlTreeBuilder tb) {
        switch (t.asEndTag().normalName()) {
            case "html":
                return processHtmlEndTag(t, tb);
            case "head":
                return processHeadEndTag(t, tb);
            case "body":
                return processBodyEndTag(t, tb);
            case "template":
                return processTemplateEndTag(t, tb);
            // ...
            default:
                return processDefaultEndTag(t, tb);
        }
    }

    private boolean processHtmlEndTag(Token t, HtmlTreeBuilder tb) {
        return t.asEndTag().normalName().equals("html") && processHtmlEndTagImpl(t, tb);
    }

    private boolean processHtmlEndTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processHeadEndTag(Token t, HtmlTreeBuilder tb) {
        return t.asEndTag().normalName().equals("head") && processHeadEndTagImpl(t, tb);
    }

    private boolean processHeadEndTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processBodyEndTag(Token t, HtmlTreeBuilder tb) {
        return t.asEndTag().normalName().equals("body") && processBodyEndTagImpl(t, tb);
    }

    private boolean processBodyEndTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processTemplateEndTag(Token t, HtmlTreeBuilder tb) {
        return t.asEndTag().normalName().equals("template") && processTemplateEndTagImpl(t, tb);
    }

    private boolean processTemplateEndTagImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    // ...

    private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
        return isCharacter(t) && processCharacterImpl(t, tb);
    }

    private boolean processCharacterImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processComment(Token t, HtmlTreeBuilder tb) {
        return isComment(t) && processCommentImpl(t, tb);
    }

    private boolean processCommentImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
        return isDoctype(t) && processDoctypeImpl(t, tb);
    }

    private boolean processDoctypeImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processEOF(Token t, HtmlTreeBuilder tb) {
        return isEOF(t) && processEOFImpl(t, tb);
    }

    private boolean processEOFImpl(Token t, HtmlTreeBuilder tb) {
        // ...
    }
}

private boolean isStartTag(Token t) {
    return t.type == Token.TokenType.StartTag;
}

private boolean isEndTag(Token t) {
    return t.type == Token.TokenType.EndTag;
}

private boolean isCharacter(Token t) {
    return t.type == Token.TokenType.Character;
}

private boolean isComment(Token t) {
    return t.type == Token.TokenType.Comment;
}

private boolean isDoctype(Token t) {
    return t.type == Token.TokenType.Doctype;
}

private boolean isEOF(Token t) {
    return t.type == Token.TokenType.EOF;
}