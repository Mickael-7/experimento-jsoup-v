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
import org.jsoup.nodes.TreeWalker;
import org.jsoup.nodes.TreeWalkerState;
import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeWalker;
import org.jsoup.nodes.TreeWalkerState;
import org.jsoup.nodes.TreeWalkerStateConstants;
import org.jsoup.nodes.TreeWalkerStateConstants;
import org.jsoup.nodes.TreeWalkerStateConstants;
import org.jsoup.nodes.TreeWalkerStateConstants;
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;

public enum HtmlTreeBuilderState {

    Initial {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isWhitespace()) {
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
            } else if (t.isWhitespace()) {
                tb.insertWhitespaceNode(t.asCharacter());
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(BeforeHead);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), BeforeHtmlToHead)) {
                tb.processEndTag(t.asEndTag());
                return tb.process(t);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },

    BeforeHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isWhitespace()) {
                tb.insertWhitespaceNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return InBody.process(t, tb);
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("head")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(InHead);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), BeforeHtmlToHead)) {
                tb.processEndTag(t.asEndTag());
                return tb.process(t);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },

    InHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isWhitespace()) {
                tb.insertWhitespaceNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
                return tb.process(t);
            } else if (t.isEndTag()) {
                tb.processEndTag(t.asEndTag());
                return tb.process(t);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },

    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isWhitespace()) {
                tb.insertWhitespaceNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return tb.process(t, InBody);
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("body")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(InBody);
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("frameset")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(InFrameset);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), AfterHeadBody)) {
                tb.error(this);
                return false;
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },

    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
                return tb.process(t);
            } else if (t.isEndTag()) {
                tb.processEndTag(t.asEndTag());
                return tb.process(t);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },

    InFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
                return tb.process(t);
            } else if (t.isEndTag() && t.asEndTag().normalName().equals("frameset")) {
                tb.pop();
                tb.transition(AfterFrameset);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },

    AfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isWhitespace()) {
                tb.insertWhitespaceNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return tb.process(t, InBody);
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("noframes")) {
                tb.insertElementFor(t.asStartTag());
                tb.transition(InHead);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },

    InTemplate {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.processStartTag(t.asStartTag());
                return tb.process(t);
            } else if (t.isEndTag() && t.asEndTag().normalName().equals("template")) {
                tb.transition(InHead);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    };

    private static void insertWhitespaceNode(Token.Character character) {
        // implement the logic for inserting whitespace nodes
    }

    private static void insertDoctype(Token.Doctype doctype) {
        // implement the logic for inserting doctype nodes
    }

    private static void insertCommentNode(Token.Comment comment) {
        // implement the logic for inserting comment nodes
    }

    private static void insertCharacterNode(Token.Character character) {
        // implement the logic for inserting character nodes
    }

    private static void processStartTag(Token.StartTag startTag) {
        // implement the logic for processing start tags
    }

    private static void processEndTag(Token.EndTag endTag) {
        // implement the logic for processing end tags
    }

    private static boolean inSorted(String name, String[] array) {
        return StringUtil.inSorted(name, array);
    }
}