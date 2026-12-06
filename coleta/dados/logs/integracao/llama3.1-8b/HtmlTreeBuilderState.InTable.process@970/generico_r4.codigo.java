// refactored method
boolean process(Token t, HtmlTreeBuilder tb) {
    HtmlTreeBuilderState state = tb.state();
    return state.process(t, tb);
}

// new method to handle whitespace
private static boolean isWhitespace(Token t) {
    if (t.isCharacter()) {
        String data = t.asCharacter().getData();
        return StringUtil.isBlank(data);
    }
    return false;
}

// extracted method to handle frameset characters
private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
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

// extracted method to handle foreign content
private boolean processAsHtml(Token t, HtmlTreeBuilder tb) {
    return tb.state().process(t, tb);
}

// extracted method to handle breakout to HTML
private boolean breakoutToHtml(Token t, HtmlTreeBuilder tb) {
    // https://html.spec.whatwg.org/multipage/parsing.html#parsing-main-inforeign
    while (!tb.getStack().isEmpty()) {
        Element current = tb.currentElement();
        if (isHtmlEl(current)
            || HtmlTreeBuilder.isMathmlTextIntegration(current)
            || HtmlTreeBuilder.isHtmlIntegration(current))
            break;
        tb.pop();
    }
    return processAsHtml(t, tb);
}

// extracted method to handle text state
private void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
    if (state != null)
        tb.tokeniser.transition(state);
    tb.markInsertionMode();
    tb.transition(Text);
    tb.insertElementFor(startTag);
}

// extracted method to merge attributes
private static void mergeAttributes(Token.StartTag source, Element dest) {
    if (!source.hasAttributes()) return;
    Attributes destAttrs = dest.attributes();
    source.finaliseAttributeRanges(source.treeBuilder.settings);
    for (Attribute attr : source.attributes) { // only iterates public attributes
        if (destAttrs.size() >= Token.Tag.MaxAttributes) break; // repeated html and body tags share the same limit as a single start tag
        if (!destAttrs.hasKey(attr.getKey())) {
            Range.AttributeRange range = attr.sourceRange(); // grab before its parent changes
            destAttrs.put(attr);
            NodeInternals.attributeRange(destAttrs, attr.getKey(), range);
        }
    }
}