public class HtmlTreeBuilder {
    // ... other code ...

    public boolean process(Token t, HtmlTreeBuilderState state) {
        return state.process(t, this);
    }

    // ... other code ...

    private void insertElementFor(Token.StartTag startTag) {
        // ... code ...
    }

    private void insertEmptyElementFor(Token.StartTag startTag) {
        // ... code ...
    }

    private void insertCommentNode(Token.Comment comment) {
        // ... code ...
    }

    private void insertCharacterNode(Token.Character c) {
        // ... code ...
    }

    private void insertCharacterNode(Token.Character c, boolean foreign) {
        // ... code ...
    }

    private void insertCharacterNode(Token.Character c, Element parent) {
        // ... code ...
    }

    private void insertForeignElementFor(Token.StartTag startTag, String namespace) {
        // ... code ...
    }

    private void insertAdopted(Element newElement, Element commonAncestor) {
        // ... code ...
    }

    private void clearFormattingElementsToLastMarker() {
        // ... code ...
    }

    private void clearStackToTableBodyContext() {
        // ... code ...
    }

    private void clearStackToTableRowContext() {
        // ... code ...
    }

    private void clearStackToTableContext() {
        // ... code ...
    }

    private void clearStackToHeadContext() {
        // ... code ...
    }

    private void popStackToClose(String name) {
        // ... code ...
    }

    private void popStackToCloseAnyNamespace(String name) {
        // ... code ...
    }

    private void pushActiveFormattingElements(Element el) {
        // ... code ...
    }

    private void pushTemplateMode(HtmlTreeBuilderState state) {
        // ... code ...
    }

    private void popTemplateMode() {
        // ... code ...
    }

    private void markInsertionMode() {
        // ... code ...
    }

    private void transition(HtmlTreeBuilderState state) {
        // ... code ...
    }

    private void onNodeInserted(Node node) {
        // ... code ...
    }

    private void setHeadElement(Element head) {
        // ... code ...
    }

    private void push(Element el) {
        // ... code ...
    }

    private void pop() {
        // ... code ...
    }

    private void trackNodePosition(Node node, boolean track) {
        // ... code ...
    }

    private void maybeSetBaseUri(Element el) {
        // ... code ...
    }

    private void startNoscript(Token.StartTag startTag) {
        // ... code ...
    }

    private void startNoscript(Token.Character c) {
        // ... code ...
    }

    private void insertMarkerToFormattingElements() {
        // ... code ...
    }

    private void insertMarkerToFormattingElements(Element parent) {
        // ... code ...
    }

    private void error(HtmlTreeBuilderState state) {
        // ... code ...
    }

    private void error() {
        // ... code ...
    }

    private void error(HtmlTreeBuilderState state, Token t) {
        // ... code ...
    }

    private void generateImpliedEndTags(String tagName) {
        // ... code ...
    }

    private void generateImpliedEndTags() {
        // ... code ...
    }

    private void generateImpliedEndTags(String tagName, String... tagNames) {
        // ... code ...
    }

    private void generateImpliedEndTags(String... tagNames) {
        // ... code ...
    }

    private boolean isInActiveFormattingElements(Element el) {
        // ... code ...
    }

    private void removeFromActiveFormattingElements(Element el) {
        // ... code ...
    }

    private void replaceActiveFormattingElement(Element el, Element newEl) {
        // ... code ...
    }

    private Element recreateElement(Element el) {
        // ... code ...
    }

    private Element recreateElement(Element el, String namespace) {
        // ... code ...
    }

    private String namespace(Element el) {
        // ... code ...
    }

    private String namespace(Element el, String namespace) {
        // ... code ...
    }

    private void replaceFormattingElement(Element oldEl, Element newEl, int index) {
        // ... code ...
    }

    private boolean isInActiveFormattingElements(Element el, String namespace) {
        // ... code ...
    }

    private boolean isParsingTemplateContents() {
        // ... code ...
    }

    private void setFormElement(Element el) {
        // ... code ...
    }

    private void insertFormElement(Token.StartTag startTag, boolean isTemplate) {
        // ... code ...
    }

    private void insertFormElement(Token.StartTag startTag, String namespace, boolean isTemplate) {
        // ... code ...
    }

    private void insertFormElement(Token.StartTag startTag, Element parent, boolean isTemplate) {
        // ... code ...
    }

    private void insertFormElement(Token.StartTag startTag, String namespace, Element parent, boolean isTemplate) {
        // ... code ...
    }

    private void processFramesetCharacters(Token.Character character) {
        // ... code ...
    }

    private void processFramesetCharacters(Token.Character character, HtmlTreeBuilderState state) {
        // ... code ...
    }

    private void processFramesetCharacters(Token.Character character, HtmlTreeBuilderState state, HtmlTreeBuilderState currentState) {
        // ... code ...
    }

    private void processWithFosterInserts(Token t) {
        // ... code ...
    }

    private void processWithFosterInserts(Token t, HtmlTreeBuilderState state) {
        // ... code ...
    }

    private void processWithFosterInserts(Token t, HtmlTreeBuilderState state, HtmlTreeBuilderState currentState) {
        // ... code ...
    }

    private void processStartTag(String tagName) {
        // ... code ...
    }

    private void processEndTag(String tagName) {
        // ... code ...
    }

    private void processStartTag(Token.StartTag startTag) {
        // ... code ...
    }

    private void processEndTag(Token.EndTag endTag) {
        // ... code ...
    }

    private void process(Token t) {
        // ... code ...
    }

    private void process(Token t, HtmlTreeBuilderState state) {
        // ... code ...
    }

    private void process(Token t, HtmlTreeBuilderState state, HtmlTreeBuilderState currentState) {
        // ... code ...
    }

    private void trackNodePosition(Node node, boolean track) {
        // ... code ...
    }

    private void trackNodePosition(Node node, boolean track, HtmlTreeBuilderState state) {
        // ... code ...
    }

    private void trackNodePosition(Node node, boolean track, HtmlTreeBuilderState state, HtmlTreeBuilderState currentState) {
        // ... code ...
    }
}

public enum HtmlTreeBuilderState {
    // ... other states ...

    private boolean process(Token t, HtmlTreeBuilder tb) {
        // ... code ...
        return true;
    }

    private boolean process(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        // ... code ...
        return true;
    }

    private boolean process(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state, HtmlTreeBuilderState currentState) {
        // ... code ...
        return true;
    }
}