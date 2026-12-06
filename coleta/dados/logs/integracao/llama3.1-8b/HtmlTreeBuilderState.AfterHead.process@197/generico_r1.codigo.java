enum HtmlTreeBuilderState {
    // ...

    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterHead(t, tb);
        }
    };

    private boolean processAfterHead(Token t, HtmlTreeBuilder tb) {
        if (t.isCharacter()) {
            return processCharacter(t, tb);
        } else if (t.isComment()) {
            return processComment(t, tb);
        } else if (t.isDoctype()) {
            return processDoctype(t, tb);
        } else if (t.isStartTag()) {
            return processStartTag(t, tb);
        } else if (t.isEndTag()) {
            return processEndTag(t, tb);
        } else if (t.isEOF()) {
            return processEof(t, tb);
        } else {
            return processOther(t, tb);
        }
    }

    private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter());
        } else {
            tb.error(this);
            tb.processWithFosterInserts(t);
        }
        return true;
    }

    private boolean processComment(Token t, HtmlTreeBuilder tb) {
        if (tb.getDocument().quirksMode() == Document.QuirksMode.quirks) {
            tb.insertCommentNode(t.asComment());
        } else {
            tb.error(this);
        }
        return true;
    }

    private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        return false;
    }

    private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
        return processStartTagInternal(t, tb);
    }

    private boolean processStartTagInternal(Token t, HtmlTreeBuilder tb) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();

        if (name.equals("html")) {
            return tb.process(t, InBody);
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
        } else if (name.equals("head")) {
            tb.error(this);
            return false;
        } else {
            return anythingElse(t, tb);
        }
    }

    private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
        String name = t.asEndTag().normalName();

        if (inSorted(name, AfterHeadBody)) {
            anythingElse(t, tb);
        } else if (name.equals("template")) {
            tb.process(t, InHead);
        } else {
            tb.error(this);
            return false;
        }
        return true;
    }

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        tb.processStartTag("body");
        tb.framesetOk(true);
        return tb.process(t);
    }

    private boolean processEof(Token t, HtmlTreeBuilder tb) {
        return true;
    }

    private boolean processOther(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        return false;
    }

    private static boolean isWhitespace(Token t) {
        if (t.isCharacter()) {
            String data = t.asCharacter().getData();
            return StringUtil.isBlank(data);
        }
        return false;
    }

    private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        String data = character.getData();
        if (StringUtil.isBlank(data)) {
            tb.insertCharacterNode(character);
            return;
        }

        tb.error(state);
        String whitespace = data.replaceAll("[^\\t\\n\\f\\r ]", ""); // ignore text, but keep whitespace in the same token
        if (!whitespace.isEmpty()) {
            character.data(whitespace); // reuse the token to keep its source range
            tb.insertCharacterNode(character);
        }
    }

    private static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
        if (state != null)
            tb.tokeniser.transition(state);
        tb.markInsertionMode();
        tb.transition(Text);
        tb.insertElementFor(startTag);
    }

    private static final String[] InHeadEmpty = new String[]{"base", "basefont", "bgsound", "link"};
    private static final String[] InHeadRaw = new String[]{"noframes", "style"};
    private static final String[] InHeadEnd = new String[]{"body", "br", "html"};
    private static final String[] AfterHeadBody = new String[]{"body", "br", "html"};
    private static final String[] BeforeHtmlToHead = new String[]{"body", "br", "head", "html", };
    private static final String[] InBodyStartToHead = new String[]{"base", "basefont", "bgsound", "link", "meta", "noframes", "script", "style", "template", "title"};
    private static final String[] InBodyStartPClosers = new String[]{"address", "article", "aside", "blockquote", "center", "details", "dialog", "dir", "div", "dl",
        "fieldset", "figcaption", "figure", "footer", "header", "hgroup", "main", "menu", "nav", "ol",
        "p", "search", "section", "summary", "ul"};
    private static final String[] Headings = new String[]{"h1", "h2", "h3", "h4", "h5", "h6"};
    private static final String[] InBodyStartLiBreakers = new String[]{"address", "div", "p"};
    private static final String[] DdDt = new String[]{"dd", "dt"};
    private static final String[] InBodyStartApplets = new String[]{"applet", "marquee", "object"};
    private static final String[] InBodyStartMedia = new String[]{"param", "source", "track"};
    private static final String[] InBodyStartInputAttribs = new String[]{"action", "name", "prompt"};
    private static final String[] InBodyStartDrop = new String[]{"caption", "col", "colgroup", "frame", "head", "tbody", "td", "tfoot", "th", "thead", "tr"};
    private static final String[] InBodyEndClosers = new String[]{"address", "article", "aside", "blockquote", "button", "center", "details", "dialog", "dir", "div",
        "dl", "fieldset", "figcaption", "figure", "footer", "header", "hgroup", "listing", "main", "menu",
        "nav", "ol", "pre", "search", "section", "select", "summary", "ul"};
    private static final String[] InBodyEndOtherErrors = new String[] {"body", "dd", "dt", "html", "li", "optgroup", "option", "p", "rb", "rp", "rt", "rtc", "tbody", "td", "tfoot", "th", "thead", "tr"};
    private static final String[] InBodyEndAdoptionFormatters = new String[]{"a", "b", "big", "code", "em", "font", "i", "nobr", "s", "small", "strike", "strong", "tt", "u"};
    private static final String[] InTableToBody = new String[]{"tbody", "tfoot", "thead"};
    private static final String[] InTableAddBody = new String[]{"td", "th", "tr"};
    private static final String[] InTableToHead = new String[]{"script", "style", "template"};
    private static final String[] InCellNames = new String[]{"td", "th"};
    private static final String[] InCellBody = new String[]{"body", "caption", "col", "colgroup", "html"};
    private static final String[] InCellTable = new String[]{ "table", "tbody", "tfoot", "thead", "tr"};
    private static final String[] InCellCol = new String[]{"caption", "col", "colgroup", "tbody", "td", "tfoot", "th", "thead", "tr"};
    private static final String[] InTableEndErr = new String[]{"body", "caption", "col", "colgroup", "html", "tbody", "td", "tfoot", "th", "thead", "tr"};
    private static final String[] InTableFoster = new String[]{"table", "tbody", "tfoot", "thead", "tr"};
    private static final String[] InTableBodyExit = new String[]{"caption", "col", "colgroup", "tbody", "tfoot", "thead"};
    private static final String[] InTableBodyEndIgnore = new String[]{"body", "caption", "col", "colgroup", "html", "td", "th", "tr"};
    private static final String[] InRowMissing = new String[]{"caption", "col", "colgroup", "tbody", "tfoot", "thead", "tr"};
    private static final String[] InRowIgnore = new String[]{"body", "caption", "col", "colgroup", "html", "td", "th"};
    private static final String[] InTableEndIgnore = new String[]{"tbody", "tfoot