package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.Document;

import java.util.ArrayList;

public enum HtmlTreeBuilderState {
    Initial {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    BeforeHtml {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    BeforeHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    Text {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InTable {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InTableText {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InCaption {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InColumnGroup {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InTableBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InRow {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InCell {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InTemplate {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    AfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    InFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    AfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    AfterAfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    AfterAfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },
    ForeignContent {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    };

    private boolean processToken(Token t, HtmlTreeBuilder tb) {
        if (t == null) {
            throw new NullPointerException("Token cannot be null");
        }
        if (tb == null) {
            throw new NullPointerException("HtmlTreeBuilder cannot be null");
        }

        switch (t.type) {
            case Character:
                if (t.asCharacter() == null) {
                    throw new NullPointerException("Character token cannot be null");
                }
                return processCharacterToken(t, tb);
            case Comment:
                if (t.asComment() == null) {
                    throw new NullPointerException("Comment token cannot be null");
                }
                return processCommentToken(t, tb);
            case Doctype:
                if (t.asDoctype() == null) {
                    throw new NullPointerException("Doctype token cannot be null");
                }
                return processDoctypeToken(t, tb);
            case EOF:
                return processEoftoken(t, tb);
            case StartTag:
                if (t.asStartTag() == null) {
                    throw new NullPointerException("Start tag token cannot be null");
                }
                return processStartTagToken(t, tb);
            case EndTag:
                if (t.asEndTag() == null) {
                    throw new NullPointerException("End tag token cannot be null");
                }
                return processEndTagToken(t, tb);
            default:
                throw new UnsupportedOperationException("Unsupported token type: " + t.type);
        }
    }

    private boolean processCharacterToken(Token.Character c, HtmlTreeBuilder tb) {
        if (c == null) {
            throw new NullPointerException("Character token cannot be null");
        }
        if (tb == null) {
            throw new NullPointerException("HtmlTreeBuilder cannot be null");
        }

        if (c.hasNull) {
            c.data(c.getData().replace("\u0000", ""));
        }

        tb.insertCharacterNode(c);

        return true;
    }

    private boolean processCommentToken(Token.Comment c, HtmlTreeBuilder tb) {
        if (c == null) {
            throw new NullPointerException("Comment token cannot be null");
        }
        if (tb == null) {
            throw new NullPointerException("HtmlTreeBuilder cannot be null");
        }

        tb.insertCommentNode(c);

        return true;
    }

    private boolean processDoctypeToken(Token.Doctype d, HtmlTreeBuilder tb) {
        if (d == null) {
            throw new NullPointerException("Doctype token cannot be null");
        }
        if (tb == null) {
            throw new NullPointerException("HtmlTreeBuilder cannot be null");
        }

        tb.error(this);

        return false;
    }

    private boolean processEoftoken(Token.EOF e, HtmlTreeBuilder tb) {
        if (e == null) {
            throw new NullPointerException("EOF token cannot be null");
        }
        if (tb == null) {
            throw new NullPointerException("HtmlTreeBuilder cannot be null");
        }

        tb.error(this);

        return true;
    }

    private boolean processStartTagToken(Token.StartTag start, HtmlTreeBuilder tb) {
        if (start == null) {
            throw new NullPointerException("Start tag token cannot be null");
        }
        if (tb == null) {
            throw new NullPointerException("HtmlTreeBuilder cannot be null");
        }

        tb.insertElementFor(start);

        return true;
    }

    private boolean processEndTagToken(Token.EndTag end, HtmlTreeBuilder tb) {
        if (end == null) {
            throw new NullPointerException("End tag token cannot be null");
        }
        if (tb == null) {
            throw new NullPointerException("HtmlTreeBuilder cannot be null");
        }

        tb.error(this);

        return false;
    }
}