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
import org.jsoup.nodes.TreeBuilderState.ForeignContent;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.*;

public enum HtmlTreeBuilderState {
    Initial {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInitialState(t, tb);
        }
    },
    BeforeHtml {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleBeforeHtmlState(t, tb);
        }
    },
    BeforeHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleBeforeHeadState(t, tb);
        }
    },
    InHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInHeadState(t, tb);
        }
    },
    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleAfterHeadState(t, tb);
        }
    },
    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInBodyState(t, tb);
        }
    },
    Text {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleTextState(t, tb);
        }
    },
    InTable {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInTableState(t, tb);
        }
    },
    InTableText {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInTableTextState(t, tb);
        }
    },
    InCaption {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInCaptionState(t, tb);
        }
    },
    InColumnGroup {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInColumnGroupState(t, tb);
        }
    },
    InTableBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInTableBodyState(t, tb);
        }
    },
    InRow {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInRowState(t, tb);
        }
    },
    InCell {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInCellState(t, tb);
        }
    },
    InTemplate {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInTemplateState(t, tb);
        }
    },
    AfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleAfterBodyState(t, tb);
        }
    },
    InFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleInFramesetState(t, tb);
        }
    },
    AfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleAfterFramesetState(t, tb);
        }
    },
    AfterAfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleAfterAfterBodyState(t, tb);
        }
    },
    AfterAfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleAfterAfterFramesetState(t, tb);
        }
    },
    ForeignContent {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return handleForeignContentState(t, tb);
        }
    };

    private static boolean handleInitialState(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            return true;
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isDoctype()) {
            Token.Doctype d = t.asDoctype();
            String name = tb.settings.preserveTagCase() ? d.getName() : asciiLowerCase(d.getName());
            DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
            doctype.setPubSysKey(d.getPubSysKey());
            tb.getDocument().appendChild(doctype);
            tb.onNodeInserted(doctype);
            if (d.isForceQuirks() || !doctype.name().equals("html") || equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
                tb.getDocument().quirksMode(Document.QuirksMode.quirks);
            tb.transition(BeforeHtml);
        } else {
            tb.getDocument().quirksMode(Document.QuirksMode.quirks); // missing doctype
            tb.transition(BeforeHtml);
            return tb.process(t); // re-process token
        }
        return true;
    }

    private static boolean handleBeforeHtmlState(Token t, HtmlTreeBuilder tb) {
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
            return anythingElse(t, tb);
        } else if (t.isEndTag()) {
            tb.error(this);
            return false;
        } else {
            return anythingElse(t, tb);
        }
        return true;
    }

    private static boolean handleBeforeHeadState(Token t, HtmlTreeBuilder tb) {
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

    private static boolean handleInHeadState(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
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
                    Element el = tb.insertEmptyElementFor(start);
                    // jsoup special: update base the first time it is seen
                    if (name.equals("base") && el.hasAttr("href"))
                        tb.maybeSetBaseUri(el);
                } else if (name.equals("meta")) {
                    tb.insertEmptyElementFor(start);
                } else if (name.equals("title")) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (inSorted(name, InHeadRaw)) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (name.equals("noscript")) {
                    tb.startNoscript(start);
                } else if (name.equals("script")) {
                    // skips some script rules as won't execute them
                    HandleTextState(start, tb, TokeniserState.ScriptData);
                } else if (name.equals("head")) {
                    tb.error(this);
                    return false;
                } else if (name.equals("template")) {
                    tb.insertElementFor(start);
                    tb.insertMarkerToFormattingElements();
                    tb.framesetOk