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
import org.jsoup.nodes.TreeBuilderState.HtmlTreeBuilder;
import org.jsoup.nodes.TreeBuilderState.HtmlTreeBuilderState;
import org.jsoup.nodes.TreeBuilderState.InBody;
import org.jsoup.nodes.TreeBuilderState.InCaption;
import org.jsoup.nodes.TreeBuilderState.InColumnGroup;
import org.jsoup.nodes.TreeBuilderState.InFrameset;
import org.jsoup.nodes.TreeBuilderState.InRow;
import org.jsoup.nodes.TreeBuilderState.InTable;
import org.jsoup.nodes.TreeBuilderState.InTableBody;
import org.jsoup.nodes.TreeBuilderState.InTableText;
import org.jsoup.nodes.TreeBuilderState.InTemplate;
import org.jsoup.nodes.TreeBuilderState.InForeignContent;
import org.jsoup.nodes.TreeBuilderState.Text;
import org.jsoup.nodes.TreeBuilderState.AfterAfterBody;
import org.jsoup.nodes.TreeBuilderState.AfterAfterFrameset;
import org.jsoup.nodes.TreeBuilderState.AfterBody;
import org.jsoup.nodes.TreeBuilderState.AfterFrameset;
import org.jsoup.nodes.TreeBuilderState.ForeignContent;
import org.jsoup.nodes.TreeBuilderState.Initial;

import java.util.ArrayList;

public enum HtmlTreeBuilderState {
    Initial {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInitial(t, tb);
        }
    },
    BeforeHtml {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processBeforeHtml(t, tb);
        }
    },
    BeforeHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processBeforeHead(t, tb);
        }
    },
    InHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInHead(t, tb);
        }
    },
    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterHead(t, tb);
        }
    },
    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInBody(t, tb);
        }
    },
    Text {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processText(t, tb);
        }
    },
    InTable {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTable(t, tb);
        }
    },
    InTableText {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTableText(t, tb);
        }
    },
    InCaption {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInCaption(t, tb);
        }
    },
    InColumnGroup {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInColumnGroup(t, tb);
        }
    },
    InTableBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTableBody(t, tb);
        }
    },
    InRow {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInRow(t, tb);
        }
    },
    InCell {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInCell(t, tb);
        }
    },
    InTemplate {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTemplate(t, tb);
        }
    },
    AfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterBody(t, tb);
        }
    },
    AfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterFrameset(t, tb);
        }
    },
    AfterAfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterAfterBody(t, tb);
        }
    },
    AfterAfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterAfterFrameset(t, tb);
        }
    },
    InForeignContent {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInForeignContent(t, tb);
        }
    };

    private boolean processInitial(Token t, HtmlTreeBuilder tb) {
        if (t.isWhitespace()) {
            return true;
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isDoctype()) {
            Token.Doctype d = t.asDoctype();
            String name = tb.settings.preserveTagCase() ? d.getName() : StringUtil.asciiLowerCase(d.getName());
            DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
            doctype.setPubSysKey(d.getPubSysKey());
            tb.getDocument().appendChild(doctype);
            tb.onNodeInserted(doctype);
            if (d.isForceQuirks() || !doctype.name().equals("html") || StringUtil.equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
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
        } else if (t.isWhitespace()) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
        } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
            tb.insertElementFor(t.asStartTag());
            tb.transition(BeforeHead);
        } else if (t.isEndTag() && (Constants.inSorted(t.asEndTag().normalName(), BeforeHtmlToHead))) {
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
        if (t.isWhitespace()) {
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
        } else if (t.isEndTag() && (Constants.inSorted(t.asEndTag().normalName(), BeforeHtmlToHead))) {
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
        if (t.isWhitespace()) {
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
                } else if (Constants.inSorted(name, Constants.InHeadEmpty)) {
                    Element el = tb.insertEmptyElementFor(start);
                    // jsoup special: update base the first time it is seen
                    if (name.equals("base") && el.hasAttr("href"))
                        tb.maybeSetBaseUri(el);
                } else if (name.equals("meta")) {
                    tb.insertEmptyElementFor(start);
                } else if (name.equals("title")) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (Constants.inSorted(name, Constants.InHeadRaw)) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (name.equals("noscript")) {
                    tb.startNoscript(start);
                } else if (name.equals("script")) {
                    // skips some script rules as won't execute them
                    HandleTextState(start, tb, TokeniserState.ScriptData);
                } else if (name.equals("head")) {
                    tb.error(this);
                    return false;
                } else if