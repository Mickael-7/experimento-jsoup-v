package org.jsoup.parser;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.TokeniserState;
import org.jsoup.internal.StringUtil;
import org.jsoup.internal.Normalizer;
import org.jsoup.internal.Normalizer;
import org.jsoup.helper.Validate;
import org.jsoup.nodes.Attributes;

import java.util.ArrayList;

public class HtmlTreeBuilderState {
    private HtmlTreeBuilderState() {} // Non-instantiable utility class

    public static final HtmlTreeBuilderState Initial = new InitialHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState BeforeHtml = new BeforeHtmlHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState BeforeHead = new BeforeHeadHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InHead = new InHeadHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState AfterHead = new AfterHeadHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InBody = new InBodyHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState Text = new TextHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InTable = new InTableHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InTableText = new InTableTextHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InCaption = new InCaptionHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InColumnGroup = new InColumnGroupHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InTableBody = new InTableBodyHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InRow = new InRowHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InCell = new InCellHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InTemplate = new InTemplateHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState AfterBody = new AfterBodyHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState InFrameset = new InFramesetHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState AfterFrameset = new AfterFramesetHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState AfterAfterBody = new AfterAfterBodyHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState AfterAfterFrameset = new AfterAfterFramesetHtmlTreeBuilderState();
    public static final HtmlTreeBuilderState ForeignContent = new ForeignContentHtmlTreeBuilderState();

    public interface HtmlTreeBuilderState {
        boolean process(Token token, HtmlTreeBuilder treeBuilder);
    }

    private static class InitialHtmlTreeBuilderState implements HtmlTreeBuilderState {
        @Override
        public boolean process(Token token, HtmlTreeBuilder treeBuilder) {
            if (isWhitespace(token)) {
                return true; // ignore whitespace until we get the first content
            } else if (token.isComment()) {
                treeBuilder.insertCommentNode(token.asComment());
            } else if (token.isDoctype()) {
                Token.Doctype doctype = token.asDoctype();
                String name = treeBuilder.settings.preserveTagCase() ? doctype.getName() : Normalizer.asciiLowerCase(doctype.getName());
                DocumentType doctypeElement = new DocumentType(name, doctype.getPublicIdentifier(), doctype.getSystemIdentifier());
                doctypeElement.setPubSysKey(doctype.getPubSysKey());
                treeBuilder.getDocument().appendChild(doctypeElement);
                treeBuilder.onNodeInserted(doctypeElement);
                treeBuilder.getDocument().quirksMode(Document.QuirksMode.quirks);
                treeBuilder.transition(BeforeHtml);
            } else {
                // todo: check not iframe srcdoc
                treeBuilder.getDocument().quirksMode(Document.QuirksMode.quirks); // missing doctype
                treeBuilder.transition(BeforeHtml);
                return treeBuilder.process(token); // re-process token
            }
            return true;
        }
    }

    private static class BeforeHtmlHtmlTreeBuilderState implements HtmlTreeBuilderState {
        @Override
        public boolean process(Token token, HtmlTreeBuilder treeBuilder) {
            if (token.isDoctype()) {
                treeBuilder.error(this);
                return false;
            } else if (token.isComment()) {
                treeBuilder.insertCommentNode(token.asComment());
            } else if (isWhitespace(token)) {
                treeBuilder.insertCharacterNode(token.asCharacter()); // out of spec - include whitespace
            } else if (token.isStartTag() && token.asStartTag().normalName().equals("html")) {
                treeBuilder.insertElementFor(token.asStartTag());
                treeBuilder.transition(BeforeHead);
            } else if (token.isEndTag() && (StringUtil.inSorted(token.asEndTag().normalName(), BeforeHtmlToHead))) {
                return anythingElse(token, treeBuilder);
            } else if (token.isEndTag()) {
                treeBuilder.error(this);
                return false;
            } else {
                return anythingElse(token, treeBuilder);
            }
            return true;
        }

        private boolean anythingElse(Token token, HtmlTreeBuilder treeBuilder) {
            treeBuilder.processStartTag("html");
            treeBuilder.transition(BeforeHead);
            return treeBuilder.process(token);
        }
    }

    private static class BeforeHeadHtmlTreeBuilderState implements HtmlTreeBuilderState {
        @Override
        public boolean process(Token token, HtmlTreeBuilder treeBuilder) {
            if (isWhitespace(token)) {
                treeBuilder.insertCharacterNode(token.asCharacter()); // out of spec - include whitespace
            } else if (token.isComment()) {
                treeBuilder.insertCommentNode(token.asComment());
            } else if (token.isDoctype()) {
                treeBuilder.error(this);
                return false;
            } else if (token.isStartTag() && token.asStartTag().normalName().equals("html")) {
                return InBody.process(token, treeBuilder); // does not transition
            } else if (token.isStartTag() && token.asStartTag().normalName().equals("head")) {
                Element head = treeBuilder.insertElementFor(token.asStartTag());
                treeBuilder.setHeadElement(head);
                treeBuilder.transition(InHead);
            } else if (token.isEndTag() && (StringUtil.inSorted(token.asEndTag().normalName(), BeforeHtmlToHead))) {
                treeBuilder.processStartTag("head");
                return treeBuilder.process(token);
            } else if (token.isEndTag()) {
                treeBuilder.error(this);
                return false;
            } else {
                treeBuilder.processStartTag("head");
                return treeBuilder.process(token);
            }
            return true;
        }
    }

    private static class InHeadHtmlTreeBuilderState implements HtmlTreeBuilderState {
        @Override
        public boolean process(Token token, HtmlTreeBuilder treeBuilder) {
            if (isWhitespace(token)) {
                treeBuilder.insertCharacterNode(token.asCharacter()); // out of spec - include whitespace
                return true;
            }
            final String name;
            switch (token.type) {
                case Comment:
                    treeBuilder.insertCommentNode(token.asComment());
                    break;
                case Doctype:
                    treeBuilder.error(this);
                    return false;
                case StartTag:
                    Token.StartTag startTag = token.asStartTag();
                    name = startTag.normalName();
                    if (name.equals("html")) {
                        return InBody.process(token, treeBuilder);
                    } else if (StringUtil.inSorted(name, InHeadEmpty)) {
                        Element el = treeBuilder.insertEmptyElementFor(startTag);
                        // jsoup special: update base the first time it is seen
                        if (name.equals("base") && el.hasAttr("href"))
                            treeBuilder.maybeSetBaseUri(el);
                    } else if (name.equals("meta")) {
                        treeBuilder.insertEmptyElementFor(startTag);
                    } else if (name.equals("title")) {
                        HandleTextState(startTag, treeBuilder, treeBuilder.tagFor(startTag).textState());
                    } else if (StringUtil.inSorted(name, InHeadRaw)) {
                        HandleTextState(startTag, treeBuilder, treeBuilder.tagFor(startTag).textState());
                    } else if (name.equals("noscript")) {
                        treeBuilder.startNoscript(startTag);
                    } else if (name.equals("script")) {
                        // skips some script rules as won't execute them
                        HandleTextState(startTag, treeBuilder, TokeniserState.ScriptData);
                    } else if (name.equals("head")) {
                        treeBuilder.error(this);
                        return false;
                    } else if (name.equals("template")) {
                        treeBuilder.insertElementFor(startTag);
                        treeBuilder.insertMarkerToFormattingElements();
                        treeBuilder.framesetOk(false);
                        treeBuilder.transition(InTemplate);
                        treeBuilder.pushTemplateMode(InTemplate);
                    } else {
                        return anythingElse(token, treeBuilder);
                    }
                    break;
                case EndTag:
                    Token.EndTag endTag = token.asEndTag();
                    name = endTag.normalName();
                    if (name.equals("head")) {
                        treeBuilder.pop();
                        treeBuilder.transition(AfterHead);
                    } else if (StringUtil.inSorted(name, Constants.InHeadEnd)) {
                        return anythingElse(token, treeBuilder);
                    } else if (name.equals("template")) {
                        if (!treeBuilder.onStack(name)) {
                            treeBuilder.error(this);
                        } else {
                            treeBuilder.generateImpliedEndTags(true);
                            if (!treeBuilder.currentElementIs(name)) treeBuilder.error(this);
                            treeBuilder.popStackToClose(name);
                            treeBuilder.clearFormattingElementsToLastMarker();
                            treeBuilder.popTemplateMode();
                            treeBuilder.resetInsertionMode();
                        }
                    }
                    else {
                        treeBuilder.error(this);
                        return false;
                    }
                    break;
                default:
                    return anythingElse(token, treeBuilder);
            }
            return true;
        }

        private boolean anythingElse