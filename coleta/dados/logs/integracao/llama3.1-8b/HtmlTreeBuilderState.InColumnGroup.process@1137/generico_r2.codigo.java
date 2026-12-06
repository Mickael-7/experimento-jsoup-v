package org.jsoup.parser;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState.Constants;

/**
 * The Tree Builder's current state. Each state embodies the processing for the state, and transitions to other states.
 */
enum HtmlTreeBuilderState {
    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    Text {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InTableText {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InCaption {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InColumnGroup {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InTableBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InRow {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InCell {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InTemplate {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    AfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    InFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    AfterAfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    AfterAfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb);
        }
    };

    abstract boolean process(Token t, HtmlTreeBuilder tb);

    private boolean processState(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                return processCharacter(t, tb);
            case Comment:
                return processComment(t, tb);
            case Doctype:
                return processDoctype(t, tb);
            case StartTag:
                return processStartTag(t, tb);
            case EndTag:
                return processEndTag(t, tb);
            case EOF:
                return processEof(t, tb);
            default:
                return false;
        }
    }

    private boolean processCharacter(Token.Character c, HtmlTreeBuilder tb) {
        if (tb.isFragmentParsing()) {
            tb.error(this);
            return false;
        }

        if (c.hasNull) {
            tb.error(this);
            tb.insertCharacterNode(c);
            return true;
        }

        if (tb.inTableScope("td") || tb.inTableScope("th")) {
            tb.error(this);
            tb.processWithFosterInserts(c);
        } else if (tb.inFramesetScope()) {
            processFramesetCharacters(c, tb, this);
        } else if (tb.inForeignScope()) {
            tb.insertCharacterNode(c, true);
        } else {
            tb.insertCharacterNode(c);
        }
        return true;
    }

    private boolean processComment(Token.Comment comment, HtmlTreeBuilder tb) {
        if (tb.isFragmentParsing()) {
            tb.error(this);
            return false;
        }

        if (tb.inForeignScope()) {
            tb.insertCommentNode(comment);
        } else {
            tb.insertCommentNode(comment);
        }
        return true;
    }

    private boolean processDoctype(Token.Doctype doctype, HtmlTreeBuilder tb) {
        if (tb.isFragmentParsing()) {
            tb.error(this);
            return false;
        }

        tb.error(this);
        return false;
    }

    private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb) {
        if (tb.isFragmentParsing()) {
            tb.error(this);
            return false;
        }

        if (tb.inForeignScope()) {
            return processStartTagInForeign(startTag, tb);
        } else {
            return processStartTagInHtml(startTag, tb);
        }
    }

    private boolean processStartTagInHtml(Token.StartTag startTag, HtmlTreeBuilder tb) {
        if (startTag.name().equals("html")) {
            return tb.processStartTag(startTag);
        }

        if (startTag.name().equals("body")) {
            if (tb.inTableScope("body")) {
                tb.error(this);
                return false;
            }
            tb.insertElementFor(startTag);
            tb.framesetOk(false);
            return tb.transition(InBody);
        }

        if (startTag.name().equals("frameset")) {
            tb.error(this);
            if (tb.inTableScope("frameset")) {
                tb.error(this);
                return false;
            } else {
                tb.insertElementFor(startTag);
                return tb.transition(InFrameset);
            }
        }

        if (startTag.name().equals("form")) {
            if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
                tb.error(this);
                return false;
            }
            tb.insertFormElement(startTag, true);
            return true;
        }

        if (startTag.name().equals("plaintext")) {
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
            return true;
        }

        if (startTag.name().equals("button")) {
            if (tb.inButtonScope("button")) {
                // close and reprocess
                tb.error(this);
                tb.processEndTag("button");
                return tb.process(startTag);
            } else {
                tb.reconstructFormattingElements();
                tb.insertElementFor(startTag);
                tb.framesetOk(false);
            }
        }

        if (startTag.name().equals("nobr")) {
            tb.reconstructFormattingElements();
            if (tb.inScope("nobr")) {
                tb.error(this);
                tb.processEndTag("nobr");
                tb.reconstructFormattingElements();
            }
            tb.insertElementFor(startTag);
            tb.pushActiveFormattingElements(startTag);
        }

        if (startTag.name().equals("table")) {
            if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            tb.insertElementFor(startTag);
            tb.framesetOk(false);
            tb.transition(InTable);
            return true;
        }

        if (startTag.name().equals("input")) {
            if (tb.fragmentContextIs("select")) {
                tb.error(this);
                return false;
            }
            if (tb.inScope("select")) {
                tb.error(this);
                tb.popStackToClose("select");
            }
            tb.reconstructFormattingElements();
            tb.insertEmptyElementFor(startTag);
            if (!tb.equalsIgnoreAsciiCase(startTag.attribute("type"), "hidden"))
                tb.framesetOk(false);
            return true;
        }

        if (startTag.name().equals("hr")) {
            if (tb.inButtonScope("p")) {
                tb.processEndTag("p");
            }
            if (tb.inScope("select")) {
                tb.generateImpliedEndTags();
                if (tb.inScope("option") || tb.inScope("optgroup"))
                    tb.error(this);
            }
            tb.insertEmptyElementFor(startTag);
            tb.framesetOk(false);
            return true;
        }

        if (startTag.name().equals("image")) {
            if (tb.getFromStack("svg") == null)
                return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
            else
                tb.insertElementFor(startTag);
            return true;
        }

        if (startTag.name().equals("textarea")) {
            tb.tokeniser.ignoreLeadingLf();
            tb.framesetOk(false);
            HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
            return true