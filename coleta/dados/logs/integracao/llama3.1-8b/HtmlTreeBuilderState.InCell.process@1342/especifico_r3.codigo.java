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
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilder;

import java.util.ArrayList;

public enum HtmlTreeBuilderState {
    // ...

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
    InTable {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTable(t, tb);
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
    InFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInFrameset(t, tb);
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
    Text {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processText(t, tb);
        }
    },
    ForeignContent {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processForeignContent(t, tb);
        }
    };

    private boolean processInitial(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            return true; // ignore whitespace until we get the first content
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isDoctype()) {
            // todo: parse error check on expected doctypes
            Token.Doctype d = t.asDoctype();
            String name = tb.settings.preserveTagCase() ? d.getName() : asciiLowerCase(d.getName());
            DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
            doctype.setPubSysKey(d.getPubSysKey());
            tb.getDocument().appendChild(doctype);
            tb.onNodeInserted(doctype);
            // todo: quirk state check on more doctype ids, if deemed useful (most are ancient legacy and presumably irrelevant)
            if (d.isForceQuirks() || !doctype.name().equals("html") || equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
                tb.getDocument().quirksMode(Document.QuirksMode.quirks);
            tb.transition(BeforeHtml);
        } else {
            // todo: check not iframe srcdoc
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
            tb.insertElementFor(t.asStartTag());
            tb.transition(BeforeHead);
        } else if (t.isEndTag() && (inSorted(t.asEndTag().normalName(), BeforeHtmlToHead))) {
            return anythingElse(t, tb);
        } else if (t.isEndTag()) {
            tb.error(this);
            return false;
        } else {
            return anythingElse(t, tb);
        }
        return true;
    }

    // ...

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        tb.processStartTag("html");
        tb.transition(BeforeHead);
        return tb.process(t);
    }

    // ...

    private boolean processInHead(Token t, HtmlTreeBuilder tb) {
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

    // ...

    private boolean processInBody(Token t, HtmlTreeBuilder tb) {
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
                    tb.error(this);
                // stop parsing
                break;
            default:
                Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
        }
        return true;
    }

    // ...

    private boolean processInTable(Token t, HtmlTreeBuilder tb) {
        if (t.isCharacter() && tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), InTableFoster)) {
            tb.resetPendingTableCharacters();
            tb.markInsertionMode();
            tb.transition(InTableText);
            return tb.process(t);
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
            return true;
        } else if (t.isDoctype()) {
            tb.error(this);
            return false;
        } else if (t.isStartTag()) {
            Token.StartTag startTag = t.asStartTag();
            String name = startTag.normalName();
            if (name.equals("caption")) {
                tb.clearStackToTable