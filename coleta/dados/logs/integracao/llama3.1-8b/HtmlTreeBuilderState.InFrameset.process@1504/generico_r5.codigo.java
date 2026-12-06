package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Document;

public enum HtmlTreeBuilderState {
    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InTableText {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InCaption {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InColumnGroup {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InTableBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InRow {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InCell {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InTemplate {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    AfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    InFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    AfterAfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    AfterAfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    },
    Text {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processInternal(t, tb);
        }
    };

    private boolean processInternal(Token t, HtmlTreeBuilder tb) {
        // implementation is here
    }

    abstract boolean process(Token t, HtmlTreeBuilder tb);
}

public class HtmlTreeBuilder {
    // ...
    public void process(Token t) {
        HtmlTreeBuilderState currentState = this.state();
        if (!currentState.process(t, this)) {
            handleParseError();
        }
    }

    private void handleParseError() {
        // implement error handling here
    }
}

public class Token {
    // ...

    public Token character(String data) {
        this.type = TokenType.Character;
        this.asCharacter = new Token.Character(data);
        return this;
    }

    public Token comment(String data) {
        this.type = TokenType.Comment;
        this.asComment = new Token.Comment(data);
        return this;
    }

    public Token doctype(String name, String publicId, String systemId) {
        this.type = TokenType.Doctype;
        this.asDoctype = new Token.Doctype(name, publicId, systemId);
        return this;
    }

    public Token startTag(String name) {
        this.type = TokenType.StartTag;
        this.asStartTag = new Token.StartTag(name);
        return this;
    }

    public Token endTag(String name) {
        this.type = TokenType.EndTag;
        this.asEndTag = new Token.EndTag(name);
        return this;
    }

    // ...
}