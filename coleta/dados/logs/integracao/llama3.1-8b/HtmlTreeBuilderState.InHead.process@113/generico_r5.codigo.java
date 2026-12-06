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
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.parser.HtmlTreeBuilderState.Constants;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;

public class HtmlTreeBuilder {

    private void process(Token token, TreeBuilderState state) {
        if (state.process(token, this)) {
            switch (token.type) {
                case Character:
                    processCharacterNode(token.asCharacter());
                    break;
                case Comment:
                    processCommentNode(token.asComment());
                    break;
                case Doctype:
                    processDoctypeNode(token.asDoctype());
                    break;
                case EOF:
                    processEOFNode();
                    break;
                case StartTag:
                    processStartTag(token.asStartTag());
                    break;
                case EndTag:
                    processEndTag(token.asEndTag());
                    break;
                case XmlDecl:
                    // This state does not exist in this implementation
                    break;
            }
        }
    }

    private void processCharacterNode(Token.Character character) {
        if (!isWhitespace(character)) {
            error(TreeBuilderState.Text);
            processWithFosterInserts(character);
        } else {
            insertCharacterNode(character);
        }
    }

    private void processCommentNode(Token.Comment comment) {
        insertCommentNode(comment);
    }

    private void processDoctypeNode(Token.Doctype doctype) {
        error(TreeBuilderState.Initial);
    }

    private void processEOFNode() {
        // This state does not exist in this implementation
    }

    private void processStartTag(Token.StartTag startTag) {
        String name = startTag.normalName();
        if (inSorted(name, Constants.InHeadEmpty)) {
            insertEmptyElementFor(startTag);
        } else if (inSorted(name, Constants.InHeadRaw)) {
            insertElementFor(startTag);
            markInsertionMode();
            transition(TreeBuilderState.Text);
        } else if (inSorted(name, Constants.InHeadEnd)) {
            processEndTag(name);
        } else if (inSorted(name, Constants.BeforeHtmlToHead)) {
            processStartTag(name);
        } else if (inSorted(name, Constants.InBodyStartToHead)) {
            transition(TreeBuilderState.InHead);
        } else {
            insertElementFor(startTag);
            markInsertionMode();
            transition(TreeBuilderState.Text);
        }
    }

    private void processEndTag(Token.EndTag endTag) {
        String name = endTag.normalName();
        if (inSorted(name, Constants.InHeadEnd)) {
            processEndTag(name);
        } else if (inSorted(name, Constants.InBodyEndClosers)) {
            processEndTag(name);
        } else if (inSorted(name, Constants.InBodyEndOtherErrors)) {
            processEndTag(name);
        } else if (inSorted(name, Constants.InBodyStartApplets)) {
            processEndTag(name);
        } else {
            error(TreeBuilderState.InBody);
        }
    }

    private void processWithFosterInserts(Token token) {
        // This method does not exist in this implementation
    }

    private void insertCharacterNode(Token.Character character) {
        // This method does not exist in this implementation
    }

    private void insertCommentNode(Token.Comment comment) {
        // This method does not exist in this implementation
    }

    private void insertEmptyElementFor(Token.StartTag startTag) {
        // This method does not exist in this implementation
    }

    private void insertElementFor(Token.StartTag startTag) {
        // This method does not exist in this implementation
    }

    private void markInsertionMode() {
        // This method does not exist in this implementation
    }

    private void transition(TreeBuilderState state) {
        // This method does not exist in this implementation
    }

    private void error(TreeBuilderState state) {
        // This method does not exist in this implementation
    }

    private boolean isWhitespace(Token.Character character) {
        return StringUtil.isBlank(character.getData());
    }

    private boolean inSorted(String name, String[] array) {
        return inSorted(name, array, false);
    }

    private boolean inSorted(String name, String[] array, boolean ignoreCase) {
        if (ignoreCase) {
            return inSorted(asciiLowerCase(name), array);
        } else {
            return inSorted(name, array);
        }
    }

    private boolean inSorted(String name, String[] array) {
        for (String element : array) {
            if (equalsIgnoreAsciiCase(element, name)) {
                return true;
            }
        }
        return false;
    }

    private void pushActiveFormattingElements(Element element) {
        // This method does not exist in this implementation
    }

    private void removeFromActiveFormattingElements(Element element) {
        // This method does not exist in this implementation
    }

    private void push(Element element) {
        // This method does not exist in this implementation
    }

    private void removeFromStack(Element element) {
        // This method does not exist in this implementation
    }

    private void pop() {
        // This method does not exist in this implementation
    }

    private void popStackToClose(String name) {
        // This method does not exist in this implementation
    }

    private void popStackToCloseAnyNamespace(String name) {
        // This method does not exist in this implementation
    }

    private void popTemplateMode() {
        // This method does not exist in this implementation
    }

    private void pushTemplateMode(TreeBuilderState state) {
        // This method does not exist in this implementation
    }

    private void transition(TreeBuilderState state) {
        // This method does not exist in this implementation
    }

    private void clearFormattingElementsToLastMarker() {
        // This method does not exist in this implementation
    }

    private void markInsertionMode() {
        // This method does not exist in this implementation
    }

    private void clearStackToTableBodyContext() {
        // This method does not exist in this implementation
    }

    private void clearStackToTableRowContext() {
        // This method does not exist in this implementation
    }

    private void clearStackToTableContext() {
        // This method does not exist in this implementation
    }

    private void processFramesetCharacters(Token.Character character, TreeBuilderState state) {
        // This method does not exist in this implementation
    }

    private void processWithFosterInserts(Token token) {
        // This method does not exist in this implementation
    }

    private void processCharacterNode(Token.Character character) {
        // This method does not exist in this implementation
    }

    private void processCommentNode(Token.Comment comment) {
        // This method does not exist in this implementation
    }

    private void processDoctypeNode(Token.Doctype doctype) {
        // This method does not exist in this implementation
    }

    private void processEOFNode() {
        // This method does not exist in this implementation
    }

    private void processStartTag(Token.StartTag startTag) {
        // This method does not exist in this implementation
    }

    private void processEndTag(Token.EndTag endTag) {
        // This method does not exist in this implementation
    }

    private void insertCharacterNode(Token.Character character) {
        // This method does not exist in this implementation
    }

    private void insertCommentNode(Token.Comment comment) {
        // This method does not exist in this implementation
    }

    private void insertEmptyElementFor(Token.StartTag startTag) {
        // This method does not exist in this implementation
    }

    private void insertElementFor(Token.StartTag startTag) {
        // This method does not exist in this implementation
    }
}