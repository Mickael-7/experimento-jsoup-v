package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.DocumentType;
import org.jsoup.nodes.Element;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;

public enum HtmlTreeBuilderState {

    // ...

    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processHelper(t, tb, Initial.class);
        }
    },

    // ...

    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processHelper(t, tb, BeforeHtml.class);
        }
    },

    // ...

    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processHelper(t, tb, AfterFrameset.class);
        }
    },

    // ...

    private boolean processHelper(Token t, HtmlTreeBuilder tb, Class<? extends HtmlTreeBuilderState> stateClass) {
        if (t.isWhitespace()) {
            tb.insertCharacterNode(t.asCharacter());
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isDoctype()) {
            tb.error(stateClass);
            return false;
        } else if (t.isStartTag()) {
            Token.StartTag startTag = t.asStartTag();
            String name = startTag.normalName();
            switch (name) {
                case "html":
                    // ...
                case "frameset":
                    // ...
                default:
                    return anythingElse(t, tb);
            }
        } else if (t.isEndTag()) {
            Token.EndTag endTag = t.asEndTag();
            String name = endTag.normalName();
            switch (name) {
                case "body":
                    // ...
                case "html":
                    // ...
                default:
                    return anythingElse(t, tb);
            }
        } else {
            return anythingElse(t, tb);
        }
        return true;
    }

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        return false;
    }
}

private boolean processHelper(Token t, HtmlTreeBuilder tb, Class<? extends HtmlTreeBuilderState> stateClass) {
    // ...
}

private void mergeAttributes(Token.StartTag source, Element dest) {
    // ...
}

private static final String nullString = String.valueOf('\u0000');

private static boolean isWhitespace(Token t) {
    if (t.isCharacter()) {
        String data = t.asCharacter().getData();
        return StringUtil.isBlank(data);
    }
    return false;
}

private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    // ...
}

private static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
    // ...
}

private static final class Constants {
    // ...
}

public enum HtmlTreeBuilderState {
    // ...

    public abstract boolean process(Token t, HtmlTreeBuilder tb);

    private static boolean isWhitespace(Token t) {
        // ...
    }

    private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        // ...
    }

    private static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
        // ...
    }

    private static final class Constants {
        // ...
    }

    private static boolean processHelper(Token t, HtmlTreeBuilder tb, Class<? extends HtmlTreeBuilderState> stateClass) {
        // ...
    }

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        // ...
    }
}

public enum HtmlTreeBuilderState {
    // ...

    public abstract boolean process(Token t, HtmlTreeBuilder tb);

    private static boolean isWhitespace(Token t) {
        // ...
    }

    private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        // ...
    }

    private static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
        // ...
    }

    private static final class Constants {
        // ...
    }

    private static boolean processHelper(Token t, HtmlTreeBuilder tb, Class<? extends HtmlTreeBuilderState> stateClass) {
        // ...
    }

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private static void mergeAttributes(Token.StartTag source, Element dest) {
        // ...
    }
}