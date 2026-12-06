package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.DocumentType;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderStateConstants;
import org.jsoup.nodes.TreeBuilderStateInitial;
import org.jsoup.nodes.TreeBuilderStateAfterBody;
import org.jsoup.nodes.TreeBuilderStateAfterFrameset;
import org.jsoup.nodes.TreeBuilderStateAfterAfterBody;
import org.jsoup.nodes.TreeBuilderStateAfterAfterFrameset;
import org.jsoup.nodes.TreeBuilderStateBeforeHtml;
import org.jsoup.nodes.TreeBuilderStateBeforeHead;
import org.jsoup.nodes.TreeBuilderStateInBody;
import org.jsoup.nodes.TreeBuilderStateInCell;
import org.jsoup.nodes.TreeBuilderStateInCaption;
import org.jsoup.nodes.TreeBuilderStateInColumnGroup;
import org.jsoup.nodes.TreeBuilderStateInForeignContent;
import org.jsoup.nodes.TreeBuilderStateInFrameset;
import org.jsoup.nodes.TreeBuilderStateInHead;
import org.jsoup.nodes.TreeBuilderStateInRow;
import org.jsoup.nodes.TreeBuilderStateInTable;
import org.jsoup.nodes.TreeBuilderStateInTableBody;
import org.jsoup.nodes.TreeBuilderStateInTableText;
import org.jsoup.nodes.TreeBuilderStateInTemplate;
import org.jsoup.nodes.TreeBuilderStateText;
import org.jsoup.nodes.TreeBuilderStateConstants;
import org.jsoup.nodes.TreeBuilderStateConstantsConstants;
import org.jsoup.nodes.TreeBuilderStateInitial;
import org.jsoup.nodes.TreeBuilderStateAfterBody;
import org.jsoup.nodes.TreeBuilderStateAfterFrameset;
import org.jsoup.nodes.TreeBuilderStateAfterAfterBody;
import org.jsoup.nodes.TreeBuilderStateAfterAfterFrameset;
import org.jsoup.nodes.TreeBuilderStateBeforeHtml;
import org.jsoup.nodes.TreeBuilderStateBeforeHead;
import org.jsoup.nodes.TreeBuilderStateInBody;
import org.jsoup.nodes.TreeBuilderStateInCell;
import org.jsoup.nodes.TreeBuilderStateInCaption;
import org.jsoup.nodes.TreeBuilderStateInColumnGroup;
import org.jsoup.nodes.TreeBuilderStateInForeignContent;
import org.jsoup.nodes.TreeBuilderStateInFrameset;
import org.jsoup.nodes.TreeBuilderStateInHead;
import org.jsoup.nodes.TreeBuilderStateInRow;
import org.jsoup.nodes.TreeBuilderStateInTable;
import org.jsoup.nodes.TreeBuilderStateInTableBody;
import org.jsoup.nodes.TreeBuilderStateInTableText;
import org.jsoup.nodes.TreeBuilderStateInTemplate;
import org.jsoup.nodes.TreeBuilderStateText;
import org.jsoup.nodes.TreeBuilderStateConstants;
import org.jsoup.nodes.TreeBuilderStateConstantsConstants;
import org.jsoup.nodes.TreeBuilderStateInitial;
import org.jsoup.nodes.TreeBuilderStateAfterBody;
import org.jsoup.nodes.TreeBuilderStateAfterFrameset;
import org.jsoup.nodes.TreeBuilderStateAfterAfterBody;
import org.jsoup.nodes.TreeBuilderStateAfterAfterFrameset;
import org.jsoup.nodes.TreeBuilderStateBeforeHtml;
import org.jsoup.nodes.TreeBuilderStateBeforeHead;
import org.jsoup.nodes.TreeBuilderStateInBody;
import org.jsoup.nodes.TreeBuilderStateInCell;
import org.jsoup.nodes.TreeBuilderStateInCaption;
import org.jsoup.nodes.TreeBuilderStateInColumnGroup;
import org.jsoup.nodes.TreeBuilderStateInForeignContent;
import org.jsoup.nodes.TreeBuilderStateInFrameset;
import org.jsoup.nodes.TreeBuilderStateInHead;
import org.jsoup.nodes.TreeBuilderStateInRow;
import org.jsoup.nodes.TreeBuilderStateInTable;
import org.jsoup.nodes.TreeBuilderStateInTableBody;
import org.jsoup.nodes.TreeBuilderStateInTableText;
import org.jsoup.nodes.TreeBuilderStateInTemplate;
import org.jsoup.nodes.TreeBuilderStateText;

import java.util.ArrayList;

public class HtmlTreeBuilderState {

    public static boolean process(Token t, HtmlTreeBuilder tb) {
        // Initial state
        if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
            return true;
        } else if (t.isDoctype()) {
            return processDoctype(t, tb);
        } else if (isWhitespace(t)) {
            return processWhitespace(t, tb);
        } else {
            return processStartTag(t, tb);
        }
    }

    private static boolean processDoctype(Token t, HtmlTreeBuilder tb) {
        // todo: parse error check on expected doctypes
        Token.Doctype d = t.asDoctype();
        String name = tb.settings.preserveTagCase() ? d.getName() : asciiLowerCase(d.getName());
        DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
        doctype.setPubSysKey(d.getPubSysKey());
        tb.getDocument().appendChild(doctype);
        tb.onNodeInserted(doctype);
        // todo: quirk state check on more doctype ids, if deemed useful (most are ancient legacy and presumably irrelevant)
        if (d.isForceQuirks() || !doctype.name().equals("html") || equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
            tb.getDocument().quirksMode(Document.QuirksMode.quirks);
        return processNextToken(t, tb);
    }

    private static boolean processWhitespace(Token t, HtmlTreeBuilder tb) {
        tb.insertCharacterNode(t.asCharacter());
        return processNextToken(t, tb);
    }

    private static boolean processStartTag(Token t, HtmlTreeBuilder tb) {
        // Handle basic start tags
        if (t.asStartTag().normalName().equals("html")) {
            return processHtmlStartTag(t, tb);
        } else if (t.asStartTag().normalName().equals("head")) {
            return processHeadStartTag(t, tb);
        } else if (t.asStartTag().normalName().equals("body")) {
            return processBodyStartTag(t, tb);
        } else if (t.asStartTag().normalName().equals("frameset")) {
            return processFramesetStartTag(t, tb);
        } else if (t.asStartTag().normalName().equals("template")) {
            return processTemplateStartTag(t, tb);
        } else {
            return processOtherStartTag(t, tb);
        }
    }

    private static boolean processHtmlStartTag(Token t, HtmlTreeBuilder tb) {
        tb.insertElementFor(t.asStartTag());
        return processNextToken(t, tb);
    }

    private static boolean processHeadStartTag(Token t, HtmlTreeBuilder tb) {
        Element head = tb.insertElementFor(t.asStartTag());
        tb.setHeadElement(head);
        return processNextToken(t, tb);
    }

    private static boolean processBodyStartTag(Token t, HtmlTreeBuilder tb) {
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
        return processNextToken(t, tb);
    }

    private static boolean processFramesetStartTag(Token t, HtmlTreeBuilder tb) {
        tb.insertElementFor(t.asStartTag());
        return processNextToken(t, tb);
    }

    private static boolean processTemplateStartTag(Token t, HtmlTreeBuilder tb) {
        tb.insertElementFor(t.asStartTag());
        tb.framesetOk(false);
        tb.transition(InTemplate);
        tb.pushTemplateMode(InTemplate);
        return processNextToken(t, tb);
    }

    private static boolean processOtherStartTag(Token t, HtmlTreeBuilder tb) {
        return processNextToken(t, tb);
    }

    private static boolean processNextToken(Token t, HtmlTreeBuilder tb) {
        // Handle end tags
        if (t.isEndTag()) {
            return processEndTag(t, tb);
        }
        // Handle other tokens
        return processOtherToken(t, tb);
    }

    private static boolean processEndTag(Token t, HtmlTreeBuilder tb) {
        // Handle basic end tags
        if (t.asEndTag().normalName().equals("html")) {
            return processHtmlEndTag(t, tb);
        } else if (t.asEndTag().normalName().equals("head")) {
            return processHeadEndTag(t, tb);
        } else if (t.asEndTag().normalName().equals("body")) {
            return processBodyEndTag(t, tb);
        } else if (t.asEndTag().normalName().equals("frameset")) {
            return processFramesetEndTag(t, tb);
        } else if (t.asEndTag().normalName().equals("template")) {
            return processTemplateEndTag(t, tb);
        } else {
            return processOtherEndTag(t, tb);
        }
    }

    private static boolean processHtmlEndTag(Token t, HtmlTreeBuilder tb) {
        if (!tb.isFragmentParsing()) {
            tb.trackNodePosition(tb.getFromStack("html"), false); // track source position of close; html is left on stack, in case of trailers
            tb.transition(AfterBody);
        }
        return true;
    }

    private static boolean processHeadEndTag(Token t, HtmlTreeBuilder tb) {
        tb.pop();
        tb.transition(BeforeHtml);
        return true;
    }

    private static boolean processBodyEndTag(Token t, HtmlTreeBuilder tb) {
        tb.generateImpliedEndTags();
        if (!tb.currentElementIs("body")) tb.error(this);
        tb.popStackToClose("body");
        tb.clearFormattingElementsToLastMarker();
        tb.transition(InBody);
        return true;
    }

    private static boolean processFramesetEndTag(Token t, HtmlTreeBuilder tb) {
        if (!tb.currentElementIs("frameset")) { // spec checks if el is html; deviate to confirm we are about to pop the frameset el
            tb.error(this);
            return false;
        } else {
            tb.pop();
            if (!tb.isFragmentParsing() && !tb.currentElementIs("frameset")) {
                tb.transition(AfterFrameset