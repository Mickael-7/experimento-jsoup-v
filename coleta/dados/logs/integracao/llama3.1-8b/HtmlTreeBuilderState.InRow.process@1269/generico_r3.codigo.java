private boolean process(Token t, HtmlTreeBuilder tb) {
    HtmlTreeBuilderState state = tb.state();
    return state.process(t, tb);
}

private boolean process(Token t, HtmlTreeBuilder tb) {
    HtmlTreeBuilderState state = tb.state();
    boolean result = state.process(t, tb);
    
    if (result) {
        // Se o resultado for true, execute o código a seguir
    } else {
        // Se o resultado for false, execute o código a seguir
    }
    
    return result;
}