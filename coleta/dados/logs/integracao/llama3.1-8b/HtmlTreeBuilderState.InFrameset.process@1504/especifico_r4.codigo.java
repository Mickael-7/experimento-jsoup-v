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
import org.jsoup.nodes.RangeImpl;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState.Constants;
import org.jsoup.nodes.TreeBuilderState.Text;
import org.jsoup.nodes.TreeBuilderState.InTable;
import org.jsoup.nodes.TreeBuilderState.InCaption;
import org.jsoup.nodes.TreeBuilderState.InColumnGroup;
import org.jsoup.nodes.TreeBuilderState.InTableBody;
import org.jsoup.nodes.TreeBuilderState.InRow;
import org.jsoup.nodes.TreeBuilderState.InCell;
import org.jsoup.nodes.TreeBuilderState.InTemplate;
import org.jsoup.nodes.TreeBuilderState.InFrameset;
import org.jsoup.nodes.TreeBuilderState.AfterFrameset;
import org.jsoup.nodes.TreeBuilderState.AfterAfterBody;
import org.jsoup.nodes.TreeBuilderState.AfterAfterFrameset;
import org.jsoup.nodes.TreeBuilderState.ForeignContent;

import java.util.ArrayList;

public enum HtmlTreeBuilderState {
    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    Text {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InTableText {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InCaption {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InColumnGroup {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InTableBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InRow {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InCell {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InTemplate {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    InFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    AfterAfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    AfterAfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processState(t, tb, this);
        }
    };

    private boolean processState(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        switch (t.type) {
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(state);
                return false;
            case Character:
                if (isWhitespace(t)) {
                    tb.insertCharacterNode(t.asCharacter());
                } else {
                    tb.error(state);
                    tb.processWithFosterInserts(t);
                }
                break;
            case StartTag:
                return processStartTag(t, tb, state);
            case EndTag:
                return processEndTag(t, tb, state);
            case EOF:
                if (!tb.isFragmentParsing()) {
                    tb.error(state);
                    return false;
                } else {
                    tb.error(state);
                    return true;
                }
            default:
                Validate.wtf("Unexpected state: " + t.type);
        }
        return true;
    }

    private boolean processStartTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();
        switch (name) {
            case "html":
                return processHtmlTag(t, tb, state);
            case "body":
                return processBodyTag(t, tb, state);
            case "frameset":
                return processFramesetTag(t, tb, state);
            case "table":
                return processTableTag(t, tb, state);
            case "tr":
                return processTrTag(t, tb, state);
            case "td":
            case "th":
                return processTdTag(t, tb, state);
            case "col":
                return processColTag(t, tb, state);
            case "colgroup":
                return processColgroupTag(t, tb, state);
            case "template":
                return processTemplateTag(t, tb, state);
            case "script":
                return processScriptTag(t, tb, state);
            case "style":
                return processStyleTag(t, tb, state);
            case "noscript":
                return processNoscriptTag(t, tb, state);
            case "plaintext":
                return processPlaintextTag(t, tb, state);
            case "textarea":
                return processTextareaTag(t, tb, state);
            case "input":
                return processInputTag(t, tb, state);
            case "form":
                return processFormTag(t, tb, state);
            case "fieldset":
                return processFieldsetTag(t, tb, state);
            case "legend":
                return processLegendTag(t, tb, state);
            case "option":
                return processOptionTag(t, tb, state);
            case "optgroup":
                return processOptgroupTag(t, tb, state);
            case "area":
                return processAreaTag(t, tb, state);
            case "img":
                return processImgTag(t, tb, state);
            case "map":
                return processMapTag(t, tb, state);
            case "br":
                return processBrTag(t, tb, state);
            case "wbr":
                return processWbrTag(t, tb, state);
            case "b":
            case "big":
            case "code":
            case "em":
            case "font":
            case "i":
            case "s":
            case "small":
            case "strike":
            case "strong":
            case "tt":
            case "u":
                return processFormattingTag(t, tb, state);
            default:
                return processUnknownTag(t, tb, state);
        }
    }

    private boolean processHtmlTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.error(state);
        return false;
    }

    private boolean processBodyTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.error(state);
        return false;
    }

    private boolean processFramesetTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.insertElementFor(t.asStartTag());
        return true;
    }

    private boolean processTableTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InTable);
        return true;
    }

    private boolean processTrTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableRowContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InRow);
        return true;
    }

    private boolean processTdTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableCellContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InCell);
        return true;
    }

    private boolean processColTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableColContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InColumnGroup);
        return true;
    }

    private boolean processColgroupTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.clearStackToTableColgroupContext();
        tb.insertElementFor(t.asStartTag());
        tb.transition(InColumnGroup);
        return true;
    }

    private boolean processTemplateTag(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.pop();
        tb.transition(InHead);