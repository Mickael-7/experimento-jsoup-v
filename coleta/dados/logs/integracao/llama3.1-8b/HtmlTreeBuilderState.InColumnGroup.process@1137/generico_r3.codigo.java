// Método process(Token, HtmlTreeBuilder) refatorado
boolean process(Token t, HtmlTreeBuilder tb) {
    switch (tb.state()) {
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
            throw new AssertionError("Unexpected state: " + tb.state());
    }
}

// Novo método processInitial(Token, HtmlTreeBuilder)
private boolean processInitial(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processBeforeHtml(Token, HtmlTreeBuilder)
private boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processBeforeHead(Token, HtmlTreeBuilder)
private boolean processBeforeHead(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInHead(Token, HtmlTreeBuilder)
private boolean processInHead(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processAfterHead(Token, HtmlTreeBuilder)
private boolean processAfterHead(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInBody(Token, HtmlTreeBuilder)
private boolean processInBody(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processText(Token, HtmlTreeBuilder)
private boolean processText(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInTable(Token, HtmlTreeBuilder)
private boolean processInTable(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInTableText(Token, HtmlTreeBuilder)
private boolean processInTableText(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInCaption(Token, HtmlTreeBuilder)
private boolean processInCaption(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInColumnGroup(Token, HtmlTreeBuilder)
private boolean processInColumnGroup(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInTableBody(Token, HtmlTreeBuilder)
private boolean processInTableBody(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInRow(Token, HtmlTreeBuilder)
private boolean processInRow(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInCell(Token, HtmlTreeBuilder)
private boolean processInCell(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInTemplate(Token, HtmlTreeBuilder)
private boolean processInTemplate(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processAfterBody(Token, HtmlTreeBuilder)
private boolean processAfterBody(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processInFrameset(Token, HtmlTreeBuilder)
private boolean processInFrameset(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processAfterFrameset(Token, HtmlTreeBuilder)
private boolean processAfterFrameset(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processAfterAfterBody(Token, HtmlTreeBuilder)
private boolean processAfterAfterBody(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processAfterAfterFrameset(Token, HtmlTreeBuilder)
private boolean processAfterAfterFrameset(Token t, HtmlTreeBuilder tb) {
    // ...
}

// Novo método processForeignContent(Token, HtmlTreeBuilder)
private boolean processForeignContent(Token t, HtmlTreeBuilder tb) {
    // ...
}