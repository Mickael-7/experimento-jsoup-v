public class HtmlTreeBuilder {
    // ...

    private enum State {
        Initial,
        BeforeHtml,
        BeforeHead,
        InHead,
        AfterHead,
        InBody,
        InTable,
        InTableText,
        InCaption,
        InColumnGroup,
        InTableBody,
        InRow,
        InCell,
        InTemplate,
        AfterBody,
        InFrameset,
        AfterFrameset,
        AfterAfterBody,
        AfterAfterFrameset,
        ForeignContent;
    }

    public boolean process(Token token, State state) {
        return process(token, this, state);
    }

    private boolean process(Token token, HtmlTreeBuilder treeBuilder, State state) {
        State currentState = state;
        switch (currentState) {
            case Initial:
                return processInitial(token, treeBuilder);
            case BeforeHtml:
                return processBeforeHtml(token, treeBuilder);
            case BeforeHead:
                return processBeforeHead(token, treeBuilder);
            case InHead:
                return processInHead(token, treeBuilder);
            case AfterHead:
                return processAfterHead(token, treeBuilder);
            case InBody:
                return processInBody(token, treeBuilder);
            case InTable:
                return processInTable(token, treeBuilder);
            case InTableText:
                return processInTableText(token, treeBuilder);
            case InCaption:
                return processInCaption(token, treeBuilder);
            case InColumnGroup:
                return processInColumnGroup(token, treeBuilder);
            case InTableBody:
                return processInTableBody(token, treeBuilder);
            case InRow:
                return processInRow(token, treeBuilder);
            case InCell:
                return processInCell(token, treeBuilder);
            case InTemplate:
                return processInTemplate(token, treeBuilder);
            case AfterBody:
                return processAfterBody(token, treeBuilder);
            case InFrameset:
                return processInFrameset(token, treeBuilder);
            case AfterFrameset:
                return processAfterFrameset(token, treeBuilder);
            case AfterAfterBody:
                return processAfterAfterBody(token, treeBuilder);
            case AfterAfterFrameset:
                return processAfterAfterFrameset(token, treeBuilder);
            case ForeignContent:
                return processForeignContent(token, treeBuilder);
        }
        return true;
    }

    // ...

    private boolean processInitial(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processBeforeHtml(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processBeforeHead(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInHead(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processAfterHead(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInBody(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInTable(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInTableText(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInCaption(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInColumnGroup(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInTableBody(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInRow(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInCell(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInTemplate(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processAfterBody(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processInFrameset(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processAfterFrameset(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processAfterAfterBody(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processAfterAfterFrameset(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }

    private boolean processForeignContent(Token token, HtmlTreeBuilder treeBuilder) {
        // ...
    }
}