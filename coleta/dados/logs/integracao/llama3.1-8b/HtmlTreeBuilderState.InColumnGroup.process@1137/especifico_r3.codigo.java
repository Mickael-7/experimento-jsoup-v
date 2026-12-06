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
import org.jsoup.nodes.TreeBuilderState.Constants;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.*;

public enum HtmlTreeBuilderState {
    Initial {
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                return true; // ignore whitespace until we get the first content
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                return processDoctype(t, tb);
            } else {
                return processOther(t, tb);
            }
        }

        private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
            Token.Doctype d = t.asDoctype();
            String name = tb.settings.preserveTagCase() ? d.getName() : asciiLowerCase(d.getName());
            DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
            doctype.setPubSysKey(d.getPubSysKey());
            tb.getDocument().appendChild(doctype);
            tb.onNodeInserted(doctype);
            if (d.isForceQuirks() || !doctype.name().equals("html") || equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
                tb.getDocument().quirksMode(Document.QuirksMode.quirks);
            tb.transition(BeforeHtml);
            return true;
        }

        private boolean processOther(Token t, HtmlTreeBuilder tb) {
            tb.getDocument().quirksMode(Document.QuirksMode.quirks); // missing doctype
            tb.transition(BeforeHtml);
            return tb.process(t); // re-process token
        }
    },
    BeforeHtml {
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(BeforeHead);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), BeforeHtmlToHead)) {
                return processEndTag(t, tb);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                return processOther(t, tb);
            }
        }

        private boolean processOther(Token t, HtmlTreeBuilder tb) {
            tb.processStartTag("html");
            tb.transition(BeforeHead);
            return tb.process(t);
        }

        private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
            tb.processStartTag("html");
            return tb.process(t);
        }
    },
    BeforeHead {
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return InBody.process(t, tb); // does not transition
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
                Element head = tb.insertElementFor(t.asStartTag());
                tb.setHeadElement(head);
                tb.transition(InHead);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), BeforeHtmlToHead)) {
                tb.processStartTag("head");
                return tb.process(t);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.processStartTag("head");
                return tb.process(t);
            }
        }
    },
    InHead {
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
                return true;
            }
            final String name;
            switch (t.type) {
                case Comment:
                    tb.insertCommentNode(t.asComment());
                    break;
                case Doctype:
                    tb.error(this);
                    return false;
                case StartTag:
                    Token.StartTag start = t.asStartTag();
                    name = start.normalName();
                    if (name.equals("html")) {
                        return InBody.process(t, tb);
                    } else if (inSorted(name, InHeadEmpty)) {
                        return processEmptyElement(t, tb);
                    } else if (name.equals("meta")) {
                        return processMeta(t, tb);
                    } else if (name.equals("title")) {
                        return processTitle(t, tb);
                    } else if (inSorted(name, InHeadRaw)) {
                        return processRaw(t, tb);
                    } else if (name.equals("noscript")) {
                        return processNoscript(t, tb);
                    } else if (name.equals("script")) {
                        return processScript(t, tb);
                    } else if (name.equals("head")) {
                        tb.error(this);
                        return false;
                    } else if (name.equals("template")) {
                        return processTemplate(t, tb);
                    } else {
                        return processOther(t, tb);
                    }
                    break;
                case EndTag:
                    Token.EndTag end = t.asEndTag();
                    name = end.normalName();
                    if (name.equals("head")) {
                        tb.pop();
                        tb.transition(AfterHead);
                    } else if (inSorted(name, Constants.InHeadEnd)) {
                        return processEndTag(t, tb);
                    } else if (name.equals("template")) {
                        return processTemplateEnd(t, tb);
                    }
                    else {
                        tb.error(this);
                        return false;
                    }
                    break;
                default:
                    return processOther(t, tb);
            }
            return true;
        }

        private boolean processEmptyElement(Token t, HtmlTreeBuilder tb) {
            Element el = tb.insertEmptyElementFor(t.asStartTag());
            // jsoup special: update base the first time it is seen
            if (t.asStartTag().normalName().equals("base") && el.hasAttr("href"))
                tb.maybeSetBaseUri(el);
            return true;
        }

        private boolean processMeta(Token t, HtmlTreeBuilder tb) {
            tb.insertEmptyElementFor(t.asStartTag());
            return true;
        }

        private boolean processTitle(Token t, HtmlTreeBuilder tb) {
            return tb.process(t, InHead);
        }

        private boolean processRaw(Token t, HtmlTreeBuilder tb) {
            return tb.process(t, InHead);
        }

        private boolean processNoscript(Token t, HtmlTreeBuilder tb) {
            tb.startNoscript(t.asStartTag());
            return true;
        }

        private boolean processScript(Token t, HtmlTreeBuilder tb) {
            return tb.process(t, InHead);
        }

        private boolean processTemplate(Token t, HtmlTreeBuilder tb) {
            tb.insertElementFor(t.asStartTag());
            tb.transition(InTemplate);
            tb.pushTemplateMode(InTemplate);
            return true;
        }

        private boolean processTemplateEnd(Token t, HtmlTreeBuilder tb) {
            if (!tb.onStack("template")) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(true);
                if (!tb.currentElementIs("template")) tb.error(this);
                tb.popStackToClose("template");
                tb.clearFormattingElementsToLastMarker();
                tb.popTemplateMode();
                tb.resetInsertionMode();
            }
            return true;
        }

        private boolean processOther(Token t, HtmlTreeBuilder tb) {
            tb.processStartTag("head");
            return tb.process(t);
        }
    },
    AfterHead {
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
                    tb.framesetOk(false);
                    tb.transition(InBody);
                } else if (name.equals("frameset")) {
                    tb.insertElementFor(startTag);
                    tb.transition(InFrameset);
                } else if (inSorted(name, InBodyStartToHead)) {
                    tb.error(this);
                    Element head =