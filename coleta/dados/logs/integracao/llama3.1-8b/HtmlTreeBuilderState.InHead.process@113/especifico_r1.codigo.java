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
    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInitial(t, tb);
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processBeforeHtml(t, tb);
        }
    },
    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processBeforeHead(t, tb);
        }
    },
    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInHead(t, tb);
        }
    },
    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterHead(t, tb);
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInBody(t, tb);
        }
    },
    Text {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processText(t, tb);
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTable(t, tb);
        }
    },
    InTableText {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTableText(t, tb);
        }
    },
    InCaption {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInCaption(t, tb);
        }
    },
    InColumnGroup {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInColumnGroup(t, tb);
        }
    },
    InTableBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTableBody(t, tb);
        }
    },
    InRow {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInRow(t, tb);
        }
    },
    InCell {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInCell(t, tb);
        }
    },
    InTemplate {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTemplate(t, tb);
        }
    },
    AfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterBody(t, tb);
        }
    },
    InFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInFrameset(t, tb);
        }
    },
    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterFrameset(t, tb);
        }
    },
    AfterAfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterAfterBody(t, tb);
        }
    },
    AfterAfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterAfterFrameset(t, tb);
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processForeignContent(t, tb);
        }
    };

    private boolean processInitial(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            return true; // ignore whitespace until we get the first content
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isDoctype()) {
            tb.insertDoctypeNode(t.asDoctype());
        } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
            tb.getDocument().appendChild(tb.getDocumentType());
            tb.onNodeInserted(tb.getDocumentType());
            tb.getDocument().quirksMode(Document.QuirksMode.quirks);
            tb.transition(BeforeHtml);
        } else {
            tb.getDocument().quirksMode(Document.QuirksMode.quirks); // missing doctype
            tb.transition(BeforeHtml);
            return tb.process(t); // re-process token
        }
        return true;
    }

    private boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
        if (t.isDoctype()) {
            tb.error(this);
            return false;
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
        } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
            tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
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

    private boolean processBeforeHead(Token t, HtmlTreeBuilder tb) {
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
            tb.getDocument().appendChild(tb.insertElementFor(t.asStartTag()));
            tb.setHeadElement(tb.getDocument().getHeadElement());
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
        return true;
    }

    private boolean processInHead(Token t, HtmlTreeBuilder tb) {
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
                    tb.getDocument().appendChild(tb.insertEmptyElementFor(start));
                    // jsoup special: update base the first time it is seen
                    if (name.equals("base") && tb.getDocument().getHeadElement().hasAttr("href"))
                        tb.maybeSetBaseUri(tb.getDocument().getHeadElement());
                } else if (name.equals("meta")) {
                    tb.getDocument().appendChild(tb.insertEmptyElementFor(start));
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
                    tb.getDocument().appendChild(tb.insertElementFor(start));
                    tb.insertMarkerToFormattingElements();
                    tb.framesetOk(false);
                    tb.transition(InTemplate);
                    tb.pushTemplateMode(InTemplate);
                } else {
                    return anythingElse(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag end = t.asEndTag();
                name = end.normalName();
                if (name.equals("head")) {
                    tb.getDocument().getHeadElement().remove();
                    tb.pop();
                    tb.transition(AfterHead);
                } else if (inSorted(name, InHeadEnd)) {
                    return anythingElse(t, tb);
                } else if (name.equals("template")) {
                    if (!tb.onStack(name)) {
                        tb.error(this);
                    } else {
                        tb.generateImpliedEndTags(true);
                        if (!tb.currentElementIs(name)) tb.error(this);