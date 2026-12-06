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
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState.Constants;
import org.jsoup.nodes.TreeBuilderState.HtmlTreeBuilderState;
import org.jsoup.nodes.TreeBuilderState.InTableFoster;
import org.jsoup.nodes.TreeBuilderState.InTemplateToHead;
import org.jsoup.nodes.TreeBuilderState.InTemplateToTable;
import org.jsoup.nodes.TreeBuilderState.InForeignToHtml;
import org.jsoup.nodes.TreeBuilderState.InHeadEmpty;
import org.jsoup.nodes.TreeBuilderState.InHeadRaw;
import org.jsoup.nodes.TreeBuilderState.InHeadEnd;
import org.jsoup.nodes.TreeBuilderState.AfterHeadBody;
import org.jsoup.nodes.TreeBuilderState.BeforeHtmlToHead;
import org.jsoup.nodes.TreeBuilderState.InBodyStartToHead;
import org.jsoup.nodes.TreeBuilderState.InBodyStartPClosers;
import org.jsoup.nodes.TreeBuilderState.Headings;
import org.jsoup.nodes.TreeBuilderState.InBodyStartLiBreakers;
import org.jsoup.nodes.TreeBuilderState.DdDt;
import org.jsoup.nodes.TreeBuilderState.InBodyStartApplets;
import org.jsoup.nodes.TreeBuilderState.InBodyStartMedia;
import org.jsoup.nodes.TreeBuilderState.InBodyStartInputAttribs;
import org.jsoup.nodes.TreeBuilderState.InBodyStartDrop;
import org.jsoup.nodes.TreeBuilderState.InBodyEndClosers;
import org.jsoup.nodes.TreeBuilderState.InBodyEndOtherErrors;
import org.jsoup.nodes.TreeBuilderState.InBodyEndAdoptionFormatters;
import org.jsoup.nodes.TreeBuilderState.InTableToBody;
import org.jsoup.nodes.TreeBuilderState.InTableAddBody;
import org.jsoup.nodes.TreeBuilderState.InTableToHead;
import org.jsoup.nodes.TreeBuilderState.InCellNames;
import org.jsoup.nodes.TreeBuilderState.InCellBody;
import org.jsoup.nodes.TreeBuilderState.InCellTable;
import org.jsoup.nodes.TreeBuilderState.InCellCol;
import org.jsoup.nodes.TreeBuilderState.InTableEndErr;
import org.jsoup.nodes.TreeBuilderState.InTableFoster;
import org.jsoup.nodes.TreeBuilderState.InTableBodyExit;
import org.jsoup.nodes.TreeBuilderState.InTableBodyEndIgnore;
import org.jsoup.nodes.TreeBuilderState.InRowMissing;
import org.jsoup.nodes.TreeBuilderState.InRowIgnore;
import org.jsoup.nodes.TreeBuilderState.InTableEndIgnore;
import org.jsoup.nodes.TreeBuilderState.InCaptionIgnore;
import org.jsoup.nodes.TreeBuilderState.InTemplateToHead;
import org.jsoup.nodes.TreeBuilderState.InTemplateToTable;
import org.jsoup.nodes.TreeBuilderState.InForeignToHtml;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;

public enum HtmlTreeBuilderState {

    // ...

    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                return true; // ignore whitespace until we get the first content
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                return processDoctype(t, tb);
            } else {
                return processAnyOtherToken(t, tb);
            }
        }
    },

    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return processStartTag("html", tb);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), BeforeHtmlToHead)) {
                return processEndTag(BeforeHtmlToHead, t, tb);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                return processAnyOtherToken(t, tb);
            }
        }
    },

    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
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
                return processStartTag("head", tb);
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
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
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
                        return processEmptyTag(start, tb);
                    } else if (name.equals("meta")) {
                        return processEmptyTag(start, tb);
                    } else if (name.equals("title")) {
                        return processTitleTag(start, tb);
                    } else if (inSorted(name, InHeadRaw)) {
                        return processRawTag(start, tb);
                    } else if (name.equals("noscript")) {
                        return processNoscriptTag(start, tb);
                    } else if (name.equals("script")) {
                        return processScriptTag(start, tb);
                    } else if (name.equals("head")) {
                        tb.error(this);
                        return false;
                    } else if (name.equals("template")) {
                        return processTemplateTag(start, tb);
                    } else {
                        return processAnyOtherTag(t, tb);
                    }
                    break;
                case EndTag:
                    Token.EndTag end = t.asEndTag();
                    name = end.normalName();
                    if (name.equals("head")) {
                        return processEndTag("head", t, tb);
                    } else if (inSorted(name, Constants.InHeadEnd)) {
                        return processEndTag(name, t, tb);
                    } else if (name.equals("template")) {
                        return processEndTag(name, t, tb);
                    }
                    else {
                        tb.error(this);
                        return false;
                    }
                    break;
                default:
                    return processAnyOtherToken(t, tb);
            }
            return true;
        }
    },

    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
            } else if (t.isStartTag()) {
                return processStartTag(t.asStartTag().normalName(), tb);
            } else if (t.isEndTag()) {
                return processEndTag(t.asEndTag().normalName(), t, tb);
            } else {
                return processAnyOtherToken(t, tb);
            }
        }
    },

    // ...

    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            switch (t.type) {
                case Character: {
                    Token.Character c = t.asCharacter();
                    c.normalizeNulls(false);
                    if (c.getData().isEmpty()) break;
                    boolean disableFrameset = tb.framesetOk() && !isWhitespace(c);
                    tb.reconstructFormattingElements();
                    tb.insertCharacterNode(c);
                    if (disableFrameset) tb.framesetOk(false);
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
                    if (tb.onStackNot(InBodyEndOtherErrors))
                        tb.error(this