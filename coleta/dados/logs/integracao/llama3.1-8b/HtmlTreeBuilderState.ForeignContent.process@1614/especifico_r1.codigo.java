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
import org.jsoup.nodes.TreeBuilderState.Constants;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;

/**
 * The Tree Builder's current state. Each state embodies the processing for the state, and transitions to other states.
 */
enum HtmlTreeBuilderState {

    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InTableText {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InCaption {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InColumnGroup {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InTableBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InRow {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InCell {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InTemplate {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    AfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    InFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    AfterAfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    AfterAfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    };

    private boolean processToken(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        switch (t.type) {
            case Character:
                return processCharacter(t, tb, state);
            case Comment:
                return processComment(t, tb, state);
            case Doctype:
                return processDoctype(t, tb, state);
            case StartTag:
                return processStartTag(t, tb, state);
            case EndTag:
                return processEndTag(t, tb, state);
            case EOF:
                return processEof(t, tb, state);
            default:
                Validate.wtf("Unexpected state: " + t.type);
        }
        return true;
    }

    private boolean processCharacter(Token.Character c, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        if (isWhitespace(c)) {
            tb.insertCharacterNode(c);
            return true;
        }
        tb.error(state);
        String whitespace = c.getData().replaceAll("[^\\t\\n\\f\\r ]", "");
        if (!whitespace.isEmpty()) {
            c.data(whitespace);
            tb.insertCharacterNode(c);
        }
        return true;
    }

    private boolean processComment(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.insertCommentNode(t.asComment());
        return true;
    }

    private boolean processDoctype(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.error(state);
        return false;
    }

    private boolean processStartTag(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        if (inSorted(startTag.normalName(), Constants.InHeadEmpty)) {
            return processTagInHead(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InHeadRaw)) {
            return processTagInHead(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.BeforeHtmlToHead)) {
            return processTagInHead(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.BeforeHtmlToHead)) {
            return processTagInHead(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InBodyStartToHead)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InBodyStartPClosers)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.Headings)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InBodyStartLiBreakers)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.DdDt)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InBodyStartApplets)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InBodyStartMedia)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InBodyStartDrop)) {
            return processTagInBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InCellNames)) {
            return processTagInCell(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InCellBody)) {
            return processTagInCell(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InCellTable)) {
            return processTagInCell(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InCellCol)) {
            return processTagInCell(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InTableToBody)) {
            return processTagInTableBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InTableAddBody)) {
            return processTagInTableBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InTableToHead)) {
            return processTagInTableBody(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InTemplateToHead)) {
            return processTagInTemplate(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InTemplateToTable)) {
            return processTagInTemplate(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InTemplateToTable)) {
            return processTagInTemplate(startTag, tb, state);
        } else if (inSorted(startTag.normalName(), Constants.InForeignToHtml)) {
            return processTagInForeign(startTag, tb, state);
        } else {
            return processTag(t, tb, state);
        }
    }

    private boolean processTagInHead(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        return processTag(startTag, tb, state);
    }

    private boolean processTagInBody(Token.StartTag startTag, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        return processTag(startTag, tb, state);
    }

    private boolean processTagInCell(Token.Start