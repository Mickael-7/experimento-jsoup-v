package org.jsoup.parser;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilder;

import java.util.ArrayList;

public class HtmlTreeBuilder {
    public boolean process(Token t, HtmlTreeBuilderState state) {
        return state.process(t, this);
    }

    public void insertCommentNode(Token.Comment comment) {
        Document document = getDocument();
        Element current = getCurrentElement();
        if (current != null) {
            NodeInternals.insertNode(current, comment);
        } else {
            document.appendChild(comment);
        }
    }

    public void insertCharacterNode(Token.Character character) {
        Document document = getDocument();
        Element current = getCurrentElement();
        if (current != null) {
            NodeInternals.insertNode(current, character);
        } else {
            document.appendChild(character);
        }
    }

    public void insertForeignElement(Token.StartTag startTag) {
        String namespace = getNamespace();
        TokeniserState tokeniserState = getTokeniserState();
        if (tokeniserState != null) {
            insertForeignElementFor(startTag, namespace);
        }
    }

    public void insertForeignElementFor(Token.StartTag startTag, String namespace) {
        Document document = getDocument();
        Element current = getCurrentElement();
        if (current != null) {
            NodeInternals.insertNode(current, startTag, namespace);
        } else {
            document.appendChild(startTag, namespace);
        }
    }

    public void insertEmptyElementFor(Token.StartTag startTag) {
        Document document = getDocument();
        Element current = getCurrentElement();
        if (current != null) {
            NodeInternals.insertNode(current, startTag);
        } else {
            document.appendChild(startTag);
        }
    }

    public void insertElementFor(Token.StartTag startTag) {
        Document document = getDocument();
        Element current = getCurrentElement();
        if (current != null) {
            NodeInternals.insertNode(current, startTag);
        } else {
            document.appendChild(startTag);
        }
    }

    private void mergeAttributes(Token.StartTag source, Element dest) {
        if (!source.hasAttributes()) return;
        Attributes destAttrs = dest.attributes();
        source.finaliseAttributeRanges(getSettings().getPreserveTagCase() ? getSettings().getPreserveTagCase() : true);
        for (Attribute attr : source.attributes) { // only iterates public attributes
            if (destAttrs.size() >= Token.Tag.MaxAttributes) break; // repeated html and body tags share the same limit as a single start tag
            if (!destAttrs.hasKey(attr.getKey())) {
                Range.AttributeRange range = attr.sourceRange(); // grab before its parent changes
                destAttrs.put(attr);
                NodeInternals.attributeRange(destAttrs, attr.getKey(), range);
            }
        }
    }

    private void processFramesetCharacters(Token.Character character, HtmlTreeBuilderState state) {
        String data = character.getData();
        if (StringUtil.isBlank(data)) {
            insertCharacterNode(character); // keep the token and its source range; no filtering needed
            return;
        }

        error(state);
        String whitespace = data.replaceAll("[^\\t\\n\\f\\r ]", ""); // ignore text, but keep whitespace in the same token
        if (!whitespace.isEmpty()) {
            character.data(whitespace); // reuse the token to keep its source range
            insertCharacterNode(character);
        }
    }

    private void HandleTextState(Token.StartTag startTag, HtmlTreeBuilderState state) {
        TokeniserState tokeniserState = getTokeniserState();
        if (tokeniserState != null) {
            tokeniserState.transition();
        }
        markInsertionMode();
        transition(state);
        insertElementFor(startTag);
    }
}

public enum HtmlTreeBuilderState {
    // ...

    public abstract boolean process(Token t, HtmlTreeBuilder tb);

    protected boolean isWhitespace(Token t) {
        if (t.isCharacter()) {
            String data = t.asCharacter().getData();
            return StringUtil.isBlank(data);
        }
        return false;
    }

    protected void error(HtmlTreeBuilderState state) {
        tb.error(state);
    }

    protected void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        tb.processFramesetCharacters(character, state);
    }

    protected void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
        tb.HandleTextState(startTag, state);
    }

    // ...
}