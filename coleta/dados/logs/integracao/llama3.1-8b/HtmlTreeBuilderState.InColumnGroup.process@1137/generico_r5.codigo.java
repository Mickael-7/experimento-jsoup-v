package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Attributes;

import java.util.ArrayList;

public class HtmlTreeBuilderState {
    // ...

    // Refactored process method
    public boolean process(Token t, HtmlTreeBuilder tb) {
        HtmlTreeBuilderState state = this;
        return process(t, tb, state);
    }

    private boolean process(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        switch (t.type) {
            case Character:
                return processCharacter(t, tb, state);
            case Comment:
                return processComment(t, tb, state);
            case Doctype:
                return processDoctype(t, tb, state);
            case StartTag:
                return processStartTag(t, tb, state);
            case EndTag:
                return processEndTag(t, tb, state);
            case EOF:
                return processEof(t, tb, state);
            default:
                return false;
        }
    }

    // Refactored methods
    private boolean processCharacter(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter());
            return true;
        }
        tb.error(state);
        String whitespace = t.asCharacter().getData().replaceAll("[^\\t\\n\\f\\r ]", "");
        if (!whitespace.isEmpty()) {
            t.asCharacter().data(whitespace);
            tb.insertCharacterNode(t.asCharacter());
        }
        return true;
    }

    private boolean processComment(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.insertCommentNode(t.asComment());
        return true;
    }

    private boolean processDoctype(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.error(state);
        return false;
    }

    private boolean processStartTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        String name = t.asStartTag().normalName();
        switch (name) {
            case "html":
                return processHtml(t, tb, state);
            case "body":
                return processBody(t, tb, state);
            case "frameset":
                return processFrameset(t, tb, state);
            case "template":
                return processTemplate(t, tb, state);
            case "col":
                return processCol(t, tb, state);
            case "tr":
                return processTr(t, tb, state);
            case "td":
            case "th":
                return processTd(t, tb, state);
            default:
                return anythingElse(t, tb, state);
        }
    }

    private boolean processEndTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        String name = t.asEndTag().normalName();
        switch (name) {
            case "table":
                return processTable(t, tb, state);
            case "template":
                return processTemplate(t, tb, state);
            case "colgroup":
                return processColgroup(t, tb, state);
            case "col":
                return processCol(t, tb, state);
            case "tr":
                return processTr(t, tb, state);
            case "td":
            case "th":
                return processTd(t, tb, state);
            default:
                return anythingElse(t, tb, state);
        }
    }

    private boolean processEof(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        if (tb.onStack("template")) {
            while (tb.onStack("template")) {
                tb.error(state);
                tb.popStackToClose("template");
                tb.clearFormattingElementsToLastMarker();
                tb.popTemplateMode();
                tb.resetInsertionMode();
            }
        }
        return true;
    }

    // Refactored methods
    private boolean processHtml(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.insertElementFor(t.asStartTag());
        tb.transition(InBody);
        return true;
    }

    private boolean processBody(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
        tb.transition(InBody);
        return true;
    }

    private boolean processFrameset(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.insertElementFor(t.asStartTag());
        return true;
    }

    private boolean processTemplate(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        if (t.asStartTag().normalName().equals("template")) {
            tb.popTemplateMode();
            tb.pushTemplateMode(InBody);
            tb.transition(InBody);
        }
        return true;
    }

    private boolean processCol(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InColumnGroup);
        return true;
    }

    private boolean processTr(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableRowContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InRow);
        return true;
    }

    private boolean processTd(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableRowContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InCell);
        tb.insertMarkerToFormattingElements();
        return true;
    }

    private boolean anythingElse(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.error(state);
        return false;
    }

    // ...
}