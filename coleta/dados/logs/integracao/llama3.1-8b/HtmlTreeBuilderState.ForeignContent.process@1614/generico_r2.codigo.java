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
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.*;

/**
 * The Tree Builder's current state. Each state embodies the processing for the state, and transitions to other states.
 */
enum HtmlTreeBuilderState {

    // ...

    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    };

    private boolean processToken(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                return processCharacter(t, tb);
            case Comment:
                return processComment(t, tb);
            case Doctype:
                return processDoctype(t, tb);
            case StartTag:
                return processStartTag(t, tb);
            case EndTag:
                return processEndTag(t, tb);
            case EOF:
                return processEof(t, tb);
            default:
                Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
        }
    }

    private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
        Token.Character c = t.asCharacter();
        // nulls produce replacement text but do not disable a later frameset
        boolean disableFrameset = tb.framesetOk() && !StringUtil.isBlank(
            c.hasNull ? c.getData().replace(nullString, "") : c.getData());
        tb.insertCharacterNode(c, true);
        if (disableFrameset) tb.framesetOk(false);
        return true;
    }

    private boolean processComment(Token t, HtmlTreeBuilder tb) {
        tb.insertCommentNode(t.asComment());
        return true;
    }

    private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        return false;
    }

    private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
        Token.StartTag start = t.asStartTag();
        if (StringUtil.in(start.normalName, InForeignToHtml))
            return breakoutToHtml(t, tb);
        if (start.normalName.equals("font") && (
            start.hasAttributeIgnoreCase("color")
                || start.hasAttributeIgnoreCase("face")
                || start.hasAttributeIgnoreCase("size")))
            return breakoutToHtml(t, tb);

        // Any other start:
        String namespace = tb.currentElNs();
        tb.insertForeignElementFor(start, namespace);
        // (self-closing handled in insert)
        // if self-closing svg script -- level and execution elided

        // seemingly not in spec, but as browser behavior, get into ScriptData state for svg script; and allow custom data tags
        TokeniserState textState = tb.tagFor(start.tagName.value(), start.normalName, namespace, tb.settings).textState();
        if (textState != null) {
            if (start.normalName.equals("script"))
                tb.tokeniser.transition(TokeniserState.ScriptData);
            else
                tb.tokeniser.transition(textState);
        }
        return true;
    }

    private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
        Token.EndTag end = t.asEndTag();
        if (end.normalName.equals("br") || end.normalName.equals("p"))
            return breakoutToHtml(t, tb);
        if (end.normalName.equals("script") && tb.currentElementIs("script", Parser.NamespaceSvg)) {
            // script level and execution elided.
            tb.pop();
            return true;
        }

        // Any other end tag
        ArrayList<Element> stack = tb.getStack();
        if (stack.isEmpty())
            Validate.wtf("Stack unexpectedly empty");
        int i = stack.size() - 1;
        Element el = stack.get(i);
        if (!el.nameIs(end.normalName))
            tb.error(this);
        while (i != 0) {
            if (el.nameIs(end.normalName)) {
                tb.popStackToCloseAnyNamespace(el.normalName());
                return true;
            }
            i--;
            el = stack.get(i);
            if (isHtmlEl(el)) {
                return processAsHtml(t, tb);
            }
        }
        return true;
    }

    private boolean processEof(Token t, HtmlTreeBuilder tb) {
        return true;
    }

    private boolean processAsHtml(Token t, HtmlTreeBuilder tb) {
        return tb.state().process(t, tb);
    }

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
}