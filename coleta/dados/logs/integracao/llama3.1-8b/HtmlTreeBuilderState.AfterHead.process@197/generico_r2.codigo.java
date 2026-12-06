private static final String[] InHeadEmpty = new String[]{"base", "basefont", "bgsound", "link"};
private static final String[] InHeadRaw = new String[]{"noframes", "style"};
private static final String[] InHeadEnd = new String[]{"body", "br", "html"};
private static final String[] AfterHeadBody = new String[]{"body", "br", "html"};
private static final String[] BeforeHtmlToHead = new String[]{"body", "br", "head", "html"};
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
private static final String[] InTableEndIgnore = new String[]{"tbody", "tfoot", "thead"};
private static final String[] InCaptionIgnore = new String[]{"body", "col", "colgroup", "html", "tbody", "td", "tfoot", "th", "thead", "tr"};
private static final String[] InTemplateToHead = new String[] {"base", "basefont", "bgsound", "link", "meta", "noframes", "script", "style", "template", "title"};
private static final String[] InTemplateToTable = new String[] {"caption", "colgroup", "tbody", "tfoot", "thead"};
private static final String[] InForeignToHtml = new String[] {"b", "big", "blockquote", "body", "br", "center", "code", "dd", "div", "dl", "dt", "em", "embed", "h1", "h2", "h3", "h4", "h5", "h6", "head", "hr", "i", "img", "li", "listing", "menu", "meta", "nobr", "ol", "p", "pre", "ruby", "s", "small", "span", "strike", "strong", "sub", "sup", "table", "tt", "u", "ul", "var"};

public static void process(Token t, HtmlTreeBuilder tb) {
    if (t == null) {
        throw new NullPointerException("Token cannot be null");
    }

    if (tb == null) {
        throw new NullPointerException("HtmlTreeBuilder cannot be null");
    }

    tb.currentToken = t;
    tb.originalState = tb.state();
    boolean result = tb.state().process(t, tb);
    tb.currentToken = null;
    return result;
}

public static void processStartTag(String name, HtmlTreeBuilder tb) {
    if (tb == null) {
        throw new NullPointerException("HtmlTreeBuilder cannot be null");
    }

    if (name == null) {
        throw new NullPointerException("Name cannot be null");
    }

    tb.pushActiveFormattingElements(tb.insertElementFor(tb.tokeniser.startTag(name)));
}

public static void processEndTag(String name, HtmlTreeBuilder tb) {
    if (tb == null) {
        throw new NullPointerException("HtmlTreeBuilder cannot be null");
    }

    if (name == null) {
        throw new NullPointerException("Name cannot be null");
    }

    if (tb.currentElement() == null || !tb.currentElement().nameIs(name)) {
        tb.error(HtmlTreeBuilderState.AfterHead);
        return;
    }

    tb.pop();
    tb.clearFormattingElementsToLastMarker();
    tb.generateImpliedEndTags();
}

public static void processWithFosterInserts(Token t, HtmlTreeBuilder tb) {
    if (tb == null) {
        throw new NullPointerException("HtmlTreeBuilder cannot be null");
    }

    if (t == null) {
        throw new NullPointerException("Token cannot be null");
    }

    tb.error(tb.state());
    tb.tokeniser.transition(TokeniserState.PlainText);
    tb.insertCharacterNode(t.asCharacter());
    tb.tokeniser.transition(TokeniserState.PlainText);
}

public static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    if (tb == null) {
        throw new NullPointerException("HtmlTreeBuilder cannot be null");
    }

    if (character == null) {
        throw new NullPointerException("Character cannot be null");
    }

    String data = character.getData();
    if (StringUtil.isBlank(data)) {
        tb.insertCharacterNode(character); // keep the token and its source range; no filtering needed
        return;
    }

    tb.error(state);
    String whitespace = data.replaceAll("[^\\t\\n\\f\\r ]", ""); // ignore text, but keep whitespace in the same token
    if (!whitespace.isEmpty()) {
        character.data(whitespace); // reuse the token to keep its source range
        tb.insertCharacterNode(character);
    }
}