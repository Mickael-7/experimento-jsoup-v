// Extrair Função: processState
private boolean processState(HtmlTreeBuilderState state, Token t, HtmlTreeBuilder tb) {
    return state.process(t, tb);
}

// Extrair Função: processStartTag
private boolean processStartTag(String name, HtmlTreeBuilder tb) {
    // Implementação do método processStartTag
}

// Extrair Função: processEndTag
private boolean processEndTag(String name, HtmlTreeBuilder tb) {
    // Implementação do método processEndTag
}

// Extrair Função: processTextState
private boolean processTextState(TokeniserState textState, HtmlTreeBuilder tb) {
    // Implementação do método processTextState
}

// Decompor Condicional: switch -> if-else
private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    if (name.equals("a")) {
        // Implementação do caso "a"
    } else if (name.equals("span")) {
        // Implementação do caso "span"
    } else if (name.equals("li")) {
        // Implementação do caso "li"
    } else {
        // Implementação do caso default
    }
}

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();
    if (name.equals("template")) {
        // Implementação do caso "template"
    } else if (name.equals("li")) {
        // Implementação do caso "li"
    } else if (name.equals("body")) {
        // Implementação do caso "body"
    } else if (name.equals("html")) {
        // Implementação do caso "html"
    } else {
        // Implementação do caso default
    }
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();
    if (name.equals("a") && tb.getActiveFormattingElement("a") != null) {
        // Implementação do caso "a"
    } else if (name.equals("span")) {
        // Implementação do caso "span"
    } else if (name.equals("li")) {
        // Implementação do caso "li"
    } else if (name.equals("html")) {
        // Implementação do caso "html"
    } else if (name.equals("body")) {
        // Implementação do caso "body"
    } else {
        // Implementação do caso default
    }
}

// Substituir Condicional Aninhada por Cláusulas de Guarda
private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName();
    if (name.equals("template") && tb.onStack("template")) {
        // Implementação do caso "template"
    } else if (name.equals("li") && tb.inListItemScope(name)) {
        // Implementação do caso "li"
    } else if (name.equals("body") && tb.inScope("body")) {
        // Implementação do caso "body"
    } else if (name.equals("html") && tb.onStack("body")) {
        // Implementação do caso "html"
    } else {
        // Implementação do caso default
    }
}

// Processamento do método process(Token, HtmlTreeBuilder)
public boolean process(Token t, HtmlTreeBuilder tb) {
    HtmlTreeBuilderState state = tb.getState();
    switch (state) {
        case Initial:
            return processInitial(t, tb);
        case BeforeHtml:
            return processBeforeHtml(t, tb);
        case BeforeHead:
            return processBeforeHead(t, tb);
        case InHead:
            return processInHead(t, tb);
        case AfterHead:
            return processAfterHead(t, tb);
        case InBody:
            return processInBody(t, tb);
        case Text:
            return processText(t, tb);
        case InTable:
            return processInTable(t, tb);
        case InTableText:
            return processInTableText(t, tb);
        case InCaption:
            return processInCaption(t, tb);
        case InColumnGroup:
            return processInColumnGroup(t, tb);
        case InTableBody:
            return processInTableBody(t, tb);
        case InRow:
            return processInRow(t, tb);
        case InCell:
            return processInCell(t, tb);
        case InTemplate:
            return processInTemplate(t, tb);
        case AfterBody:
            return processAfterBody(t, tb);
        case InFrameset:
            return processInFrameset(t, tb);
        case AfterFrameset:
            return processAfterFrameset(t, tb);
        case AfterAfterBody:
            return processAfterAfterBody(t, tb);
        case AfterAfterFrameset:
            return processAfterAfterFrameset(t, tb);
        case ForeignContent:
            return processForeignContent(t, tb);
        default:
            return false;
    }
}

// Processamento do método processState(Token, HtmlTreeBuilder)
private boolean processState(Token t, HtmlTreeBuilder tb) {
    HtmlTreeBuilderState state = tb.getState();
    return processState(state, t, tb);
}

// Processamento do método processStartTag(String, HtmlTreeBuilder)
private boolean processStartTag(String name, HtmlTreeBuilder tb) {
    // Implementação do método processStartTag
}

// Processamento do método processEndTag(String, HtmlTreeBuilder)
private boolean processEndTag(String name, HtmlTreeBuilder tb) {
    // Implementação do método processEndTag
}

// Processamento do método processTextState(TokeniserState, HtmlTreeBuilder)
private boolean processTextState(TokeniserState textState, HtmlTreeBuilder tb) {
    // Implementação do método processTextState
}

// Processamento do método processInitial(Token, HtmlTreeBuilder)
private boolean processInitial(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInitial
}

// Processamento do método processBeforeHtml(Token, HtmlTreeBuilder)
private boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processBeforeHtml
}

// Processamento do método processBeforeHead(Token, HtmlTreeBuilder)
private boolean processBeforeHead(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processBeforeHead
}

// Processamento do método processInHead(Token, HtmlTreeBuilder)
private boolean processInHead(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInHead
}

// Processamento do método processAfterHead(Token, HtmlTreeBuilder)
private boolean processAfterHead(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processAfterHead
}

// Processamento do método processInBody(Token, HtmlTreeBuilder)
private boolean processInBody(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInBody
}

// Processamento do método processText(Token, HtmlTreeBuilder)
private boolean processText(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processText
}

// Processamento do método processInTable(Token, HtmlTreeBuilder)
private boolean processInTable(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInTable
}

// Processamento do método processInTableText(Token, HtmlTreeBuilder)
private boolean processInTableText(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInTableText
}

// Processamento do método processInCaption(Token, HtmlTreeBuilder)
private boolean processInCaption(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInCaption
}

// Processamento do método processInColumnGroup(Token, HtmlTreeBuilder)
private boolean processInColumnGroup(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInColumnGroup
}

// Processamento do método processInTableBody(Token, HtmlTreeBuilder)
private boolean processInTableBody(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInTableBody
}

// Processamento do método processInRow(Token, HtmlTreeBuilder)
private boolean processInRow(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInRow
}

// Processamento do método processInCell(Token, HtmlTreeBuilder)
private boolean processInCell(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInCell
}

// Processamento do método processInTemplate(Token, HtmlTreeBuilder)
private boolean processInTemplate(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInTemplate
}

// Processamento do método processAfterBody(Token, HtmlTreeBuilder)
private boolean processAfterBody(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processAfterBody
}

// Processamento do método processInFrameset(Token, HtmlTreeBuilder)
private boolean processInFrameset(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processInFrameset
}

// Processamento do método processAfterFrameset(Token, HtmlTreeBuilder)
private boolean processAfterFrameset(Token t, HtmlTreeBuilder tb) {
    // Implementação do método processAfterFrameset
}

// Processamento do método processAfterAfterBody(Token, HtmlTreeBuilder)
private boolean processAfterAfterBody(Token t, HtmlTreeBuilder tb) {
    // Implementação do método process