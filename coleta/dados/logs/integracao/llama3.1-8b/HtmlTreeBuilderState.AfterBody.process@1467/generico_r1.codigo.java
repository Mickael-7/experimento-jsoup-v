package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.DocumentType;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Range;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;

class HtmlTreeBuilderState {

    private static final String nullString = String.valueOf('\u0000');

    private void process(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            insertWhitespace(tb, t);
            return;
        }

        switch (t.type) {
            case Comment:
                insertCommentNode(tb, t);
                break;
            case Doctype:
                processDoctype(tb, t);
                break;
            case StartTag:
                processStartTag(tb, t);
                break;
            case EndTag:
                processEndTag(tb, t);
                break;
            case Character:
                processCharacter(tb, t);
                break;
            case EOF:
                processEof(tb, t);
                break;
            default:
                throw new IllegalArgumentException("Unexpected token type: " + t.type);
        }
    }

    private void insertWhitespace(HtmlTreeBuilder tb, Token t) {
        if (tb.getDocument().quirksMode() == Document.QuirksMode.quirks) {
            tb.getDocument().appendChild(new TextNode(" "));
            tb.onNodeInserted(tb.getDocument().lastChild());
        } else {
            tb.insertCharacterNode(t.asCharacter());
        }
    }

    private void insertCommentNode(HtmlTreeBuilder tb, Token t) {
        tb.insertCommentNode(t.asComment());
    }

    private void processDoctype(HtmlTreeBuilder tb, Token t) {
        tb.error(this);
    }

    private void processStartTag(HtmlTreeBuilder tb, Token t) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        if (isHtmlEl(startTag)) {
            if (name.equals("html")) {
                tb.insertElementFor(startTag);
                tb.transition(InBody);
            } else {
                processHtmlStartTag(tb, t);
            }
        } else if (isSpecial(startTag)) {
            processSpecialStartTag(tb, t);
        } else {
            tb.insertForeignElementFor(startTag);
            tb.transition(ForeignContent);
        }
    }

    private void processHtmlStartTag(HtmlTreeBuilder tb, Token t) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        if (name.equals("body")) {
            tb.insertElementFor(startTag);
            tb.framesetOk(false);
            tb.transition(InBody);
        } else if (name.equals("frameset")) {
            tb.insertElementFor(startTag);
            tb.transition(InFrameset);
        } else if (inSorted(name, Constants.InBodyStartToHead)) {
            tb.error(this);
            tb.processStartTag("head");
            tb.transition(InHead);
        } else {
            tb.error(this);
        }
    }

    private void processSpecialStartTag(HtmlTreeBuilder tb, Token t) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        if (name.equals("template")) {
            tb.insertElementFor(startTag);
            tb.transition(InTemplate);
            tb.pushTemplateMode(InTemplate);
        } else if (name.equals("script")) {
            tb.insertEmptyElementFor(startTag);
            tb.tokeniser.transition(TokeniserState.ScriptData);
        } else {
            tb.error(this);
        }
    }

    private void processEndTag(HtmlTreeBuilder tb, Token t) {
        Token.EndTag endTag = t.asEndTag();
        String name = endTag.normalName();
        if (isHtmlEl(endTag)) {
            processHtmlEndTag(tb, t);
        } else if (isSpecial(endTag)) {
            processSpecialEndTag(tb, t);
        } else {
            tb.error(this);
        }
    }

    private void processHtmlEndTag(HtmlTreeBuilder tb, Token t) {
        Token.EndTag endTag = t.asEndTag();
        String name = endTag.normalName();
        if (name.equals("html")) {
            tb.transition(AfterAfterBody);
        } else if (name.equals("body")) {
            tb.clearFormattingElementsToLastMarker();
            tb.transition(AfterBody);
        } else if (inSorted(name, Constants.InBodyEndClosers)) {
            tb.generateImpliedEndTags();
            tb.popStackToClose(name);
        } else if (name.equals("template")) {
            tb.process(t, InHead);
        } else {
            tb.error(this);
        }
    }

    private void processSpecialEndTag(HtmlTreeBuilder tb, Token t) {
        Token.EndTag endTag = t.asEndTag();
        String name = endTag.normalName();
        if (name.equals("template")) {
            tb.pop();
            tb.popTemplateMode();
            tb.transition(InBody);
        } else if (name.equals("script")) {
            tb.pop();
            tb.transition(tb.originalState());
        } else {
            tb.error(this);
        }
    }

    private void processCharacter(HtmlTreeBuilder tb, Token t) {
        Token.Character character = t.asCharacter();
        if (tb.getDocument().quirksMode() == Document.QuirksMode.quirks) {
            tb.getDocument().appendChild(new TextNode(character.getData()));
            tb.onNodeInserted(tb.getDocument().lastChild());
        } else {
            tb.insertCharacterNode(character);
        }
    }

    private void processEof(HtmlTreeBuilder tb, Token t) {
        tb.error(this);
        tb.pop();
        tb.transition(tb.originalState());
    }

    private void insertCommentNode(Token t, HtmlTreeBuilder tb) {
        tb.insertCommentNode(t.asComment());
    }

    private boolean isWhitespace(Token t) {
        if (t.type == Token.TokenType.Character) {
            return t.asCharacter().getData().isEmpty();
        }
        return false;
    }

    private void insertForeignElementFor(Token.StartTag startTag, HtmlTreeBuilder tb) {
        tb.insertForeignElementFor(startTag);
        tb.transition(ForeignContent);
    }

    private void insertCharacterNode(Token t, HtmlTreeBuilder tb, boolean allowNulls) {
        if (t.type == Token.TokenType.Character) {
            Token.Character character = t.asCharacter();
            if (allowNulls || !character.getData().contains(nullString)) {
                tb.insertCharacterNode(character);
            }
        }
    }

    private void insertCommentNode(HtmlTreeBuilder tb, Token t) {
        tb.insertCommentNode(t.asComment());
    }

    private void insertElementFor(Token.StartTag startTag, HtmlTreeBuilder tb) {
        tb.insertElementFor(startTag);
    }

    private void insertEmptyElementFor(Token.StartTag startTag, HtmlTreeBuilder tb) {
        tb.insertEmptyElementFor(startTag);
    }

    private void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        if (character.getData().isEmpty()) {
            tb.insertCharacterNode(character);
            return;
        }

        tb.error(state);
        String whitespace = character.getData().replaceAll("[^\\t\\n\\f\\r ]", "");
        if (!whitespace.isEmpty()) {
            character.data(whitespace);
            tb.insertCharacterNode(character);
        }
    }

    private void insertCharacterNode(Token t, HtmlTreeBuilder tb) {
        tb.insertCharacterNode(t.asCharacter());
    }

    private void mergeAttributes(Token.StartTag source, Element dest) {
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

    private static class Constants {
        static final String[] InHeadEmpty = new String[]{"base", "basefont", "bgsound", "link"};
        static final String[] InHeadRaw = new String[]{"noframes", "style"};
        static final String[] InHeadEnd = new String[]{"body", "br", "html"};
        static final String[] AfterHeadBody = new String[]{"body", "br", "html"};
        static final String[] BeforeHtmlToHead = new String[]{"body", "br", "head", "html", };
        static final String[] InBodyStartToHead = new String[]{"base", "basefont", "bgsound", "link", "meta", "noframes", "script", "style", "template", "title"};
        static final String[] InBodyStartPClosers = new String[]{"address", "article", "aside", "blockquote", "center", "details", "dialog", "dir", "div", "dl",
            "fieldset", "figcaption", "figure", "footer", "header", "hgroup", "main", "menu", "nav", "ol",
            "p", "search", "section", "summary", "ul"};
        static final String[] Headings = new String[]{"h1", "h2", "h3", "h4", "h5", "h6"};
        static final String