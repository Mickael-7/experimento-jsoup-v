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
import org.jsoup.nodes.TreeBuilderState.HtmlTreeBuilder;
import org.jsoup.nodes.TreeBuilderState.HtmlTreeBuilderState;
import org.jsoup.nodes.TreeBuilderState.InCell;
import org.jsoup.nodes.TreeBuilderState.InTemplate;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.*;

public enum HtmlTreeBuilderState {
    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                return true; // ignore whitespace until we get the first content
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.processDoctype(t.asDoctype());
                tb.transition(BeforeHtml);
            } else {
                tb.processOther(t);
                tb.transition(BeforeHtml);
            }
            return true;
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                tb.processStartTag("html");
                tb.transition(BeforeHead);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), BeforeHtmlToHead)) {
                tb.processEndTag(t.asEndTag());
                return tb.process(t);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.processOther(t);
                return tb.process(t);
            }
            return true;
        }
    },
    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return InBody.process(t, tb);
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
                tb.processStartTag("head");
                tb.transition(InHead);
            } else if (t.isEndTag() && (inSorted(t.asEndTag().normalName(), BeforeHtmlToHead))) {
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
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), InHeadEmpty)) {
                tb.processEndTag(t.asEndTag());
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.processOther(t);
            }
            return true;
        }
    },
    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), AfterHeadBody)) {
                tb.processEndTag(t.asEndTag());
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.processOther(t);
            }
            return true;
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag()) {
                tb.processEndTag(t.asEndTag());
            } else {
                tb.processOther(t);
            }
            return true;
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag()) {
                tb.processEndTag(t.asEndTag());
            } else {
                tb.processOther(t);
            }
            return true;
        }
    },
    InTemplate {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag()) {
                tb.processEndTag(t.asEndTag());
            } else {
                tb.processOther(t);
            }
            return true;
        }
    },
    AfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag() && t.asEndTag().normalName().equals("html")) {
                tb.processEndTag(t.asEndTag());
                tb.transition(AfterAfterBody);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.processOther(t);
            }
            return true;
        }
    },
    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag() && t.asEndTag().normalName().equals("html")) {
                tb.processEndTag(t.asEndTag());
                tb.transition(AfterAfterFrameset);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.processOther(t);
            }
            return true;
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.processCharacter(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
            } else if (t.isEndTag()) {
                tb.processEndTag(t.asEndTag());
            } else {
                tb.processOther(t);
            }
            return true;
        }
    };

    private void processDoctype(Token.Doctype doctype) {
        String name = tb.settings.preserveTagCase() ? doctype.getName() : asciiLowerCase(doctype.getName());
        DocumentType doctypeNode =