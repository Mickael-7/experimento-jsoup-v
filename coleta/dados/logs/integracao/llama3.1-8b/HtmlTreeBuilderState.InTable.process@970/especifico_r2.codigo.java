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
import org.jsoup.nodes.TokeniserState;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderFactory;
import org.jsoup.nodes.TreeBuilderState.Constants;
import org.jsoup.nodes.TreeBuilderState.InTable;
import org.jsoup.nodes.TreeBuilderState.InTableBody;
import org.jsoup.nodes.TreeBuilderState.InTableFoster;
import org.jsoup.nodes.TreeBuilderState.InTableToBody;
import org.jsoup.nodes.TreeBuilderState.InCellNames;
import org.jsoup.nodes.TreeBuilderState.InCellCol;
import org.jsoup.nodes.TreeBuilderState.InCellTable;
import org.jsoup.nodes.TreeBuilderState.InTemplateToHead;
import org.jsoup.nodes.TreeBuilderState.InTemplateToTable;
import org.jsoup.nodes.TreeBuilderState.InForeignToHtml;
import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.TreeBuilderState;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;

import java.util.ArrayList;

public enum HtmlTreeBuilderState {
    Initial {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                return true; // ignore whitespace until we get the first content
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.insertDoctype(t.asDoctype());
                tb.transition(BeforeHtml);
            } else {
                tb.transition(BeforeHtml);
                return tb.process(t);
            }
            return true;
        }
    },
    BeforeHtml {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isCharacter() && isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(BeforeHead);
            } else if (t.isEndTag() && (inSorted(t.asEndTag().normalName(), Constants.BeforeHtmlToHead))) {
                return anythingElse(t, tb);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                return anythingElse(t, tb);
            }
            return true;
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            tb.processStartTag("html");
            tb.transition(BeforeHead);
            return tb.process(t);
        }
    },
    BeforeHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter() && isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return InBody.process(t, tb); // does not transition
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(InHead);
            } else if (t.isEndTag() && (inSorted(t.asEndTag().normalName(), Constants.BeforeHtmlToHead))) {
                tb.processStartTag("head");
                return tb.process(t);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.processStartTag("head");
                return tb.process(t);
            }
            return true;
        }
    },
    InHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                Token.StartTag startTag = t.asStartTag();
                String name = startTag.normalName();
                if (name.equals("html")) {
                    return InBody.process(t, tb);
                } else if (inSorted(name, Constants.InHeadEmpty)) {
                    tb.insertEmptyElementFor(startTag);
                } else if (name.equals("meta")) {
                    tb.insertEmptyElementFor(startTag);
                } else if (name.equals("title")) {
                    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                } else if (inSorted(name, Constants.InHeadRaw)) {
                    HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                } else if (name.equals("noscript")) {
                    tb.startNoscript(startTag);
                } else if (name.equals("script")) {
                    tb.insertElementFor(startTag);
                    tb.tokeniser.transition(TokeniserState.ScriptData);
                } else if (name.equals("head")) {
                    tb.error(this);
                    return false;
                } else if (name.equals("template")) {
                    tb.insertElementFor(startTag);
                    tb.transition(InTemplate);
                } else {
                    return anythingElse(t, tb);
                }
            } else if (t.isEndTag()) {
                String name = t.asEndTag().normalName();
                if (name.equals("head")) {
                    tb.pop();
                    tb.transition(AfterHead);
                } else if (inSorted(name, Constants.InHeadEnd)) {
                    return anythingElse(t, tb);
                } else if (name.equals("template")) {
                    tb.process(t, InHead);
                    return tb.process(t);
                } else {
                    tb.error(this);
                    return false;
                }
            } else {
                return anythingElse(t, tb);
            }
            return true;
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            tb.processEndTag("head");
            return tb.process(t);
        }
    },
    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
            } else if (t.isStartTag()) {
                Token.StartTag startTag = t.asStartTag();
                String name = startTag.normalName();
                if (name.equals("html")) {
                    return tb.process(t, InBody);
                } else if (name.equals("body")) {
                    tb.insertElementFor(startTag);
                    tb.transition(InBody);
                } else if (name.equals("frameset")) {
                    tb.insertElementFor(startTag);
                    tb.transition(InFrameset);
                } else if (inSorted(name, Constants.InBodyStartToHead)) {
                    tb.error(this);
                    Element head = tb.getHeadElement();
                    tb.push(head);
                    tb.process(t, InHead);
                    tb.removeFromStack(head);
                } else if (name.equals("head")) {
                    tb.error(this);
                    return false;
                } else {
                    anythingElse(t, tb);
                }
            } else if (t.isEndTag()) {
                String name = t.asEndTag().normalName();
                if (inSorted(name, Constants.AfterHeadBody)) {
                    anythingElse(t, tb);
                } else if (name.equals("template")) {
                    tb.process(t, InHead);
                } else {
                    tb.error(this);
                    return false;
                }
            } else {
                anythingElse(t, tb);
            }
            return true;
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            tb.processStartTag("body");
            return tb.process(t);
        }
    },
    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            switch (t.type) {
                case Character: {
                    Token.Character c = t.asCharacter();
                    c.normalizeNulls(false);
                    if (c.getData().isEmpty()) break;
                    tb.reconstructFormattingElements();
                    tb.insertCharacterNode(c);
                    break;
                }
                case Comment: {
                    tb.insertCommentNode(t.asComment());
                    break;
                }
                case Doctype: {
                    tb.error(this);
                    return false;
                }
                case StartTag:
                    return inBodyStartTag(t, tb);
                case EndTag:
                    return inBodyEndTag(t, tb);
                case EOF:
                    if (tb.templateModeSize() > 0)
                        return tb.process(t, InTemplate);
                    if (tb.onStackNot(Constants.InBodyEndOtherErrors))
                        tb.error(this);
                    // stop parsing
                    break;
                default:
                    Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
            }
            return true;
        }

        private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
            final Token.StartTag startTag = t.asStartTag();
            final