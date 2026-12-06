@Override
Token readToken() {
    if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
        if (isInInitialOrHeadStates()) {
            return tokeniser.readWhitespace();
        }
    }
    return tokeniser.read();
}

private boolean isInInitialOrHeadStates() {
    return state == HtmlTreeBuilderState.Initial 
        || state == HtmlTreeBuilderState.BeforeHtml 
        || state == HtmlTreeBuilderState.BeforeHead 
        || state == HtmlTreeBuilderState.InHead 
        || state == HtmlTreeBuilderState.AfterHead 
        || state == HtmlTreeBuilderState.InColumnGroup 
        || state == HtmlTreeBuilderState.AfterBody 
        || state == HtmlTreeBuilderState.AfterAfterBody 
        || state == HtmlTreeBuilderState.AfterAfterFrameset;
}