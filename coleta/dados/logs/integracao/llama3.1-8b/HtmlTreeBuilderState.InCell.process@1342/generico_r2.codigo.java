public enum HtmlTreeBuilderState {
    // ...

    public boolean process(Token t, HtmlTreeBuilder tb) {
        return processInternal(t, tb, this);
    }

    // ...

    private boolean processInternal(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        switch (t.type) {
            case Character:
                return processCharacter(t, tb);
            case Comment:
                return processComment(t, tb);
            case Doctype:
                return processDoctype(t, tb, state);
            case StartTag:
                return processStartTag(t, tb, state);
            case EndTag:
                return processEndTag(t, tb, state);
            case EOF:
                return processEof(t, tb);
            default:
                Validate.wtf("Unexpected state: " + t.type);
        }
        return true;
    }

    private boolean processCharacter(Token.Character t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processComment(Token.Comment t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean processDoctype(Token.Doctype t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.error(state);
        return false;
    }

    private boolean processStartTag(Token.StartTag t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        // ...
    }

    private boolean processEndTag(Token.EndTag t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        // ...
    }

    private boolean processEof(Token t, HtmlTreeBuilder tb) {
        // ...
    }
}

private static boolean processCharacter(Token.Character t, HtmlTreeBuilder tb) {
    // ...
}

private static boolean processComment(Token.Comment t, HtmlTreeBuilder tb) {
    // ...
}

private static boolean processDoctype(Token.Doctype t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    tb.error(state);
    return false;
}

private static boolean processStartTag(Token.StartTag t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    // ...
}

private static boolean processEndTag(Token.EndTag t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    // ...
}

private static boolean processEof(Token t, HtmlTreeBuilder tb) {
    // ...
}

private static void mergeAttributes(Token.StartTag source, Element dest) {
    // ...
}

private static final String nullString = String.valueOf('\u0000');

private static boolean isWhitespace(Token t) {
    // ...
}

private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    // ...
}

private static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
    // ...
}

static final class Constants {
    // ...
}