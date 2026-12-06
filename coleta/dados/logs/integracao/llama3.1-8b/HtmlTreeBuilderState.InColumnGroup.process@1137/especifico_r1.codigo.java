// Processa um token e retorna true se a transição foi bem sucedida.
// Retorna false se o token não foi aceito, ou se o estado atual não é o esperado.
// Retorna false se não houver transição de estado.
boolean process(Token t, HtmlTreeBuilder tb) {
    if (t.isWhitespace()) {
        return processWhitespace(t, tb);
    } else if (t.isComment()) {
        return processComment(t, tb);
    } else if (t.isDoctype()) {
        return processDoctype(t, tb);
    } else if (t.isStartTag()) {
        return processStartTag(t, tb);
    } else if (t.isEndTag()) {
        return processEndTag(t, tb);
    } else {
        return processOther(t, tb);
    }
}

// Processa um token de espaço em branco.
// Ignora o token e continua com a próxima iteração.
boolean processWhitespace(Token t, HtmlTreeBuilder tb) {
    tb.insertCharacterNode(t.asCharacter());
    return true;
}

// Processa um token de comentário.
// Insere o comentário no documento.
boolean processComment(Token t, HtmlTreeBuilder tb) {
    tb.insertCommentNode(t.asComment());
    return true;
}

// Processa um token de tipo doctype.
// Lança uma exceção se o token for de tipo doctype.
boolean processDoctype(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

// Processa um token de abertura de tag.
// Insere a tag aberta no documento.
boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asStartTag().normalName();
    switch (name) {
        case "html":
            return processHtmlStartTag(t, tb);
        case "body":
            return processBodyStartTag(t, tb);
        case "frameset":
            return processFramesetStartTag(t, tb);
        case "table":
            return processTableStartTag(t, tb);
        case "form":
            return processFormStartTag(t, tb);
        case "plaintext":
            return processPlaintextStartTag(t, tb);
        case "button":
            return processButtonStartTag(t, tb);
        case "nobr":
            return processNobrStartTag(t, tb);
        case "table":
            return processTableStartTag(t, tb);
        case "input":
            return processInputStartTag(t, tb);
        case "hr":
            return processHrStartTag(t, tb);
        case "image":
            return processImageStartTag(t, tb);
        case "textarea":
            return processTextareaStartTag(t, tb);
        case "xmp":
            return processXmpStartTag(t, tb);
        case "iframe":
            return processIframeStartTag(t, tb);
        case "noembed":
            return processNoembedStartTag(t, tb);
        case "noscript":
            return processNoscriptStartTag(t, tb);
        case "select":
            return processSelectStartTag(t, tb);
        case "math":
            return processMathStartTag(t, tb);
        case "svg":
            return processSvgStartTag(t, tb);
        case "h1":
        case "h2":
        case "h3":
        case "h4":
        case "h5":
        case "h6":
            return processHeadingStartTag(t, tb);
        case "pre":
        case "listing":
            return processPreStartTag(t, tb);
        case "dd":
        case "dt":
            return processDdDtStartTag(t, tb);
        case "option":
            return processOptionStartTag(t, tb);
        case "optgroup":
            return processOptgroupStartTag(t, tb);
        case "rb":
        case "rtc":
            return processRbRtcStartTag(t, tb);
        case "rp":
        case "rt":
            return processRpRtStartTag(t, tb);
        case "area":
        case "br":
        case "embed":
        case "keygen":
        case "wbr":
            return processAreaBrEmbedKeygenWbrStartTag(t, tb);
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
            return processBBigCodeEmFontISmallStrikeStrongTtUStartTag(t, tb);
        default:
            return processOtherStartTag(t, tb);
    }
}

// Processa um token de abertura de tag "html".
// Lança uma exceção se o token não for de tipo "html".
boolean processHtmlStartTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

// Processa um token de abertura de tag "body".
// Insere a tag aberta no documento.
boolean processBodyStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InBody);
    return true;
}

// Processa um token de abertura de tag "frameset".
// Insere a tag aberta no documento.
boolean processFramesetStartTag(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InFrameset);
    return true;
}

// Processa um token de abertura de tag "table".
// Insere a tag aberta no documento.
boolean processTableStartTag(Token t, HtmlTreeBuilder tb) {
    tb.clearStackToTableContext();
    tb.insertElementFor(t.asStartTag());
    tb.transition(InTable);
    return true;
}

// Processa um token de abertura de tag "form".
// Insere a tag aberta no documento.
boolean processFormStartTag(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

// Processa um token de abertura de tag "plaintext".
// Insere a tag aberta no documento.
boolean processPlaintextStartTag(Token t, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    tb.insertElementFor(t.asStartTag());
    tb.transition(Text);
    return true;
}

// Processa um token de abertura de tag "button".
// Insere a tag aberta no documento.
boolean processButtonStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    tb.framesetOk(false);
    return true;
}

// Processa um token de abertura de tag "nobr".
// Insere a tag aberta no documento.
boolean processNobrStartTag(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(t.asStartTag());
    tb.pushActiveFormattingElements(t.asStartTag());
    return true;
}

// Processa um token de abertura de tag "table".
// Insere a tag aberta no documento.
boolean processTableStartTag(Token t, HtmlTreeBuilder tb) {
    tb.clearStackToTableContext();
    tb.insertElementFor(t.asStartTag());
    tb.transition(InTable);
    return true;
}

// Processa um token de abertura de tag "input".
// Insere a tag aberta no documento.
boolean processInputStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.fragmentContextIs("select")) {
        tb.error(this);
        return false;
    }
    if (tb.inScope("select")) {
        tb.error(this);
        tb.popStackToClose("select");
    }
    tb.reconstructFormattingElements();
    tb.insertEmptyElementFor(t.asStartTag());
    if (!equalsIgnoreAsciiCase(t.asStartTag().attributes.get("type"), "hidden"))
        tb.framesetOk(false);
    return true;
}

// Processa um token de abertura de tag "hr".
// Insere a tag aberta no documento.
boolean processHrStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag("p");
    }
    if (tb.inScope("select")) {
        tb.generateImpliedEndTags();
        if (tb.inScope("option") || tb.inScope("optgroup"))
            tb.error(this);
    }
    tb.insertEmptyElementFor(t.asStartTag());
    tb.framesetOk(false);
    return true;
}

// Processa um token de abertura de tag "image".
// Insere a tag aberta no documento.
boolean processImageStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.getFromStack("svg") == null)
        return tb.process(t.name("img")); // altera <image> para <img>, a menos que esteja em svg
    else
        tb.insertElementFor(t.asStartTag());
    return true;
}

// Processa um token de abertura de tag "textarea".
// Insere a tag aberta no documento.
boolean processTextareaStartTag(Token t, HtmlTreeBuilder tb) {
    tb.tokeniser.ignoreLeadingLf();
    tb.framesetOk(false);
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

// Processa um token de abertura de tag "xmp".
// Insere a tag aberta no documento.
boolean processXmpStartTag(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) {
        tb.processEndTag