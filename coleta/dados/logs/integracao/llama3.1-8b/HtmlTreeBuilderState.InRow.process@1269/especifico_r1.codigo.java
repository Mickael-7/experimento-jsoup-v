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
import org.jsoup.nodes.TreeBuilderStateConstants;
import org.jsoup.nodes.TreeBuilderStateInitial;
import org.jsoup.nodes.TreeBuilderStateBeforeHtml;
import org.jsoup.nodes.TreeBuilderStateBeforeHead;
import org.jsoup.nodes.TreeBuilderStateInHead;
import org.jsoup.nodes.TreeBuilderStateAfterHead;
import org.jsoup.nodes.TreeBuilderStateInBody;
import org.jsoup.nodes.TreeBuilderStateInTable;
import org.jsoup.nodes.TreeBuilderStateInTableText;
import org.jsoup.nodes.TreeBuilderStateInCaption;
import org.jsoup.nodes.TreeBuilderStateInColumnGroup;
import org.jsoup.nodes.TreeBuilderStateInTableBody;
import org.jsoup.nodes.TreeBuilderStateInRow;
import org.jsoup.nodes.TreeBuilderStateInCell;
import org.jsoup.nodes.TreeBuilderStateInTemplate;
import org.jsoup.nodes.TreeBuilderStateAfterBody;
import org.jsoup.nodes.TreeBuilderStateInFrameset;
import org.jsoup.nodes.TreeBuilderStateAfterFrameset;
import org.jsoup.nodes.TreeBuilderStateForeignContent;
import org.jsoup.nodes.TreeBuilderStateConstants;
import org.jsoup.nodes.TreeBuilderStateError;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;

public class HtmlTreeBuilder {

    private TreeBuilderState state;

    public HtmlTreeBuilder() {
        this.state = new TreeBuilderStateInitial();
    }

    public void process(Token token) {
        state.process(token, this);
    }

    private void error(TreeBuilderState state) {
        this.state = new TreeBuilderStateError(state);
    }

    private void insertCommentNode(Token comment) {
        Document document = this.getDocument();
        document.appendChild(new DocumentType(comment.asComment()));
    }

    private void insertCharacterNode(Token character) {
        insertCharacterNode(character, this.getDocument());
    }

    private void insertCharacterNode(Token character, Document document) {
        document.appendChild(new Element(character.asCharacter()));
    }

    private void insertCommentNode(Token comment, Document document) {
        document.appendChild(new DocumentType(comment.asComment()));
    }

    private void pushActiveFormattingElements(Element element) {
        this.getActiveFormattingElements().add(element);
    }

    private void resetActiveFormattingElements() {
        this.setActiveFormattingElements(new ArrayList<>());
    }

    private void setHeadElement(Element head) {
        this.setHeadElement(head);
    }

    private Document getDocument() {
        return this.getDocument();
    }

    private ArrayList<Element> getActiveFormattingElements() {
        return this.getActiveFormattingElements();
    }

    private void setActiveFormattingElements(ArrayList<Element> activeFormattingElements) {
        this.activeFormattingElements = activeFormattingElements;
    }

    private void clearFormattingElementsToLastMarker() {
        this.clearFormattingElementsToLastMarker();
    }

    private void clearStackToTableContext() {
        this.clearStackToTableContext();
    }

    private void clearStackToTableBodyContext() {
        this.clearStackToTableBodyContext();
    }

    private void clearStackToTableRowContext() {
        this.clearStackToTableRowContext();
    }

    private void clearStackToTemplateContext() {
        this.clearStackToTemplateContext();
    }

    private void clearFormattingElementsToLastMarker() {
        this.clearFormattingElementsToLastMarker();
    }

    private void clearStackToTableContext() {
        this.clearStackToTableContext();
    }

    private void clearStackToTableBodyContext() {
        this.clearStackToTableBodyContext();
    }

    private void clearStackToTableRowContext() {
        this.clearStackToTableRowContext();
    }

    private void clearStackToTemplateContext() {
        this.clearStackToTemplateContext();
    }

    private void insertCommentNode(Token comment) {
        this.getDocument().appendChild(new DocumentType(comment.asComment()));
    }

    private void insertCharacterNode(Token character) {
        this.getDocument().appendChild(new Element(character.asCharacter()));
    }

    private void insertCommentNode(Token comment, Document document) {
        document.appendChild(new DocumentType(comment.asComment()));
    }

    private void insertCharacterNode(Token character, Document document) {
        document.appendChild(new Element(character.asCharacter()));
    }

    private void insertElementFor(Token startTag) {
        this.getDocument().appendChild(new Element(startTag.asStartTag()));
    }

    private void insertEmptyElementFor(Token startTag) {
        this.getDocument().appendChild(new Element(startTag.asStartTag()));
    }

    private void insertMarkerToFormattingElements() {
        this.insertMarkerToFormattingElements();
    }

    private void insertAdopted(Element newElement, Element commonAncestor) {
        this.insertAdopted(newElement, commonAncestor);
    }

    private void insertAdopted(Element newElement, Element commonAncestor) {
        this.insertAdopted(newElement, commonAncestor);
    }

    private void insertForeignElementFor(Token startTag, String namespace) {
        this.getDocument().appendChild(new Element(startTag.asStartTag()));
    }

    private void transition(TreeBuilderState state) {
        this.state = state;
    }

    private void transition(TreeBuilderState state, Token token) {
        this.state = state;
        this.state.process(token, this);
    }

    private TreeBuilderState getOriginalState() {
        return this.getOriginalState();
    }

    private void setDocument(Document document) {
        this.document = document;
    }

    private Document getDocument() {
        return this.document;
    }

    private void setError(TreeBuilderStateError state) {
        this.state = state;
    }

    private void processStartTag(String name) {
        this.getDocument().appendChild(new Element(name));
    }

    private void processEndTag(String name) {
        this.getDocument().appendChild(new Element(name));
    }

    private void push(Element element) {
        this.push(element);
    }

    private void pop() {
        this.pop();
    }

    private void popStackToClose(String name) {
        this.popStackToClose(name);
    }

    private void popStackToCloseAnyNamespace(String name) {
        this.popStackToCloseAnyNamespace(name);
    }

    private void trackNodePosition(Element element, boolean isClosing) {
        this.trackNodePosition(element, isClosing);
    }

    private void trackNodePosition(Element element, boolean isClosing) {
        this.trackNodePosition(element, isClosing);
    }

    private void pushTemplateMode(TreeBuilderState state) {
        this.pushTemplateMode(state);
    }

    private void popTemplateMode() {
        this.popTemplateMode();
    }

    private void push(TreeBuilderState state) {
        this.push(state);
    }

    private void pop() {
        this.pop();
    }

    private void setHeadElement(Element head) {
        this.headElement = head;
    }

    private void maybeSetBaseUri(Element element) {
        this.maybeSetBaseUri(element);
    }

    private void insertElementFor(Token startTag) {
        this.insertElementFor(startTag);
    }

    private void insertEmptyElementFor(Token startTag) {
        this.insertEmptyElementFor(startTag);
    }

    private void insertCommentNode(Token comment) {
        this.insertCommentNode(comment);
    }

    private void insertCharacterNode(Token character) {
        this.insertCharacterNode(character);
    }

    private void insertCharacterNode(Token character, Document document) {
        this.insertCharacterNode(character, document);
    }

    private void insertCommentNode(Token comment, Document document) {
        this.insertCommentNode(comment, document);
    }

    private void insertCharacterNode(Token character, Document document) {
        this.insertCharacterNode(character, document);
    }

    private void resetBody() {
        this.resetBody();
    }

    private void resetPendingTableCharacters() {
        this.resetPendingTableCharacters();
    }

    private void addPendingTableCharacters(Token character) {
        this.addPendingTableCharacters(character);
    }

    private void processWithFosterInserts(Token token) {
        this.processWithFosterInserts(token);
    }

    private void resetInsertionMode() {
        this.resetInsertionMode();
    }

    private void setFormElement(Element element) {
        this.formElement = element;
    }

    private void generateImpliedEndTags(String name) {
        this.generateImpliedEndTags(name);
    }

    private void generateImpliedEndTags(String name, String name2) {
        this.generateImpliedEndTags(name, name2);
    }

    private void generateImpliedEndTags() {
        this.generateImpliedEndTags();
    }

    private void generateImpliedEndTags(String name) {
        this.generateImpliedEndTags(name);
    }

    private void generateImpliedEndTags(String name, String name2) {
        this.generateImpliedEndTags(name, name2);
    }

    private void generateImpliedEndTags() {
        this.generateImpliedEndTags();
    }

    private void setDocument(Document document) {
        this.document = document;
    }

    private void setError(TreeBuilderStateError state) {
        this.state = state;
    }

    private void maybeSetBaseUri(Element element) {
        this.maybeSetBaseUri(element);
    }

    private void setFormElement(Element element) {
        this.formElement = element;
    }

    private void generateImpliedEndTags(String name) {
        this.generateImpliedEndTags(name);
    }

    private void generateImpliedEnd