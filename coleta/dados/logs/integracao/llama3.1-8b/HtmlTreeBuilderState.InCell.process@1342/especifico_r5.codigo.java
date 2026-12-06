public enum HtmlTreeBuilderState {
    // ...

    public boolean process(Token t, HtmlTreeBuilder tb) {
        return processHelper(t, tb, this);
    }

    private boolean processHelper(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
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
                return false;
        }
    }

    private boolean processCharacter(Token.Character c, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processComment(Token.Comment comment, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processDoctype(Token.Doctype doctype, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processEOF(Token.EOF eof, HtmlTreeBuilder tb) {
        // ...
    }

    // ...
}

private boolean processHelper(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    // ...
}

private boolean processCharacter(Token.Character c, HtmlTreeBuilder tb) {
    // ...
}

private boolean processComment(Token.Comment comment, HtmlTreeBuilder tb) {
    // ...
}

private boolean processDoctype(Token.Doctype doctype, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processEndTag(Token.EndTag endTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processEOF(Token.EOF eof, HtmlTreeBuilder tb) {
    // ...
}

private boolean processCharacter(Token.Character c, HtmlTreeBuilder tb) {
    // ...
}

private boolean processCharacterWhitespace(Token.Character c, HtmlTreeBuilder tb) {
    // ...
}

private boolean processCharacterData(Token.Character c, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagEmpty(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagData(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

// ...

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagEmpty(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagData(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

// ...

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagEmpty(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagData(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

// ...

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagEmpty(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagData(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

// ...

private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagEmpty(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

private boolean processStartTagData(Token.StartTag startTag, HtmlTreeBuilder tb) {
    // ...
}

// ...