package org.jsoup.parser;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.DocumentType;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Token;
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.DocumentType;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Range;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.DocumentType;

public class HtmlTreeBuilderState {
    public interface ProcessCallback {
        boolean process(Token t, HtmlTreeBuilder tb);
    }

    public static final HtmlTreeBuilderState Initial = new HtmlTreeBuilderState(ProcessCallback::processInitial);
    public static final HtmlTreeBuilderState BeforeHtml = new HtmlTreeBuilderState(ProcessCallback::processBeforeHtml);
    public static final HtmlTreeBuilderState BeforeHead = new HtmlTreeBuilderState(ProcessCallback::processBeforeHead);
    public static final HtmlTreeBuilderState InHead = new HtmlTreeBuilderState(ProcessCallback::processInHead);
    public static final HtmlTreeBuilderState AfterHead = new HtmlTreeBuilderState(ProcessCallback::processAfterHead);
    public static final HtmlTreeBuilderState InBody = new HtmlTreeBuilderState(ProcessCallback::processInBody);
    public static final HtmlTreeBuilderState InTable = new HtmlTreeBuilderState(ProcessCallback::processInTable);
    public static final HtmlTreeBuilderState InTableText = new HtmlTreeBuilderState(ProcessCallback::processInTableText);
    public static final HtmlTreeBuilderState InCaption = new HtmlTreeBuilderState(ProcessCallback::processInCaption);
    public static final HtmlTreeBuilderState InColumnGroup = new HtmlTreeBuilderState(ProcessCallback::processInColumnGroup);
    public static final HtmlTreeBuilderState InTableBody = new HtmlTreeBuilderState(ProcessCallback::processInTableBody);
    public static final HtmlTreeBuilderState InRow = new HtmlTreeBuilderState(ProcessCallback::processInRow);
    public static final HtmlTreeBuilderState InCell = new HtmlTreeBuilderState(ProcessCallback::processInCell);
    public static final HtmlTreeBuilderState InTemplate = new HtmlTreeBuilderState(ProcessCallback::processInTemplate);
    public static final HtmlTreeBuilderState AfterBody = new HtmlTreeBuilderState(ProcessCallback::processAfterBody);
    public static final HtmlTreeBuilderState InFrameset = new HtmlTreeBuilderState(ProcessCallback::processInFrameset);
    public static final HtmlTreeBuilderState AfterFrameset = new HtmlTreeBuilderState(ProcessCallback::processAfterFrameset);
    public static final HtmlTreeBuilderState AfterAfterBody = new HtmlTreeBuilderState(ProcessCallback::processAfterAfterBody);
    public static final HtmlTreeBuilderState AfterAfterFrameset = new HtmlTreeBuilderState(ProcessCallback::processAfterAfterFrameset);
    public static final HtmlTreeBuilderState ForeignContent = new HtmlTreeBuilderState(ProcessCallback::processForeignContent);

    private final ProcessCallback callback;

    private HtmlTreeBuilderState(ProcessCallback callback) {
        this.callback = callback;
    }

    public boolean process(Token t, HtmlTreeBuilder tb) {
        return callback.process(t, tb);
    }

    private static boolean processInitial(Token t, HtmlTreeBuilder tb) {
        if (t.isWhitespace()) {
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

    private static boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
        if (t.isDoctype()) {
            tb.error(this);
            return false;
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isWhitespace()) {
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

    private static boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        tb.processStartTag("html");
        tb.transition(BeforeHead);
        return tb.process(t);
    }

    private static boolean processBeforeHead(Token t, HtmlTreeBuilder tb) {
        if (t.isWhitespace()) {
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

    private static boolean processInHead(Token t, HtmlTreeBuilder tb) {
        if (t.isWhitespace()) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
        }
        final String name;
        switch (t.type) {
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                return false;
            case StartTag:
                Token.StartTag start = t.asStartTag();
                name = start.normalName();
                if (name.equals("html")) {
                    return InBody.process(t, tb);
                } else if (inSorted(name, InHeadEmpty)) {
                    Element el = tb.insertEmptyElementFor(start);
                    // jsoup special: update base the first time it is seen
                    if (name.equals("base") && el.hasAttr("href"))
                        tb.maybeSetBaseUri(el);
                } else if (name.equals("meta")) {
                    tb.insertEmptyElementFor(start);
                } else if (name.equals("title")) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (inSorted(name, InHeadRaw)) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (name.equals("noscript")) {
                    tb.startNoscript(start);
                } else if (name.equals("script")) {
                    // skips some script rules as won't execute them
                    HandleTextState(start, tb, TokeniserState.ScriptData);
                } else if (name.equals("head")) {
                    tb.error(this);
                    return false;
                } else if (name.equals("template")) {
                    tb.insertElementFor(start);
                    tb.insertMarkerToFormattingElements();
                    tb.framesetOk(false);
                    tb.transition(InTemplate);
                    tb.pushTemplateMode(InTemplate);
                } else {
                    return anythingElse(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag end = t.asEndTag();
                name = end.normalName();
                if (name.equals("head")) {
                    tb.pop();
                    tb.transition(AfterHead);
                } else if (inSorted(name, Constants.InHeadEnd)) {
                    return anythingElse(t, tb);
                } else if (name.equals("template")) {
                    if (!tb.onStack(name)) {
                        tb.error(this);
                    } else {
                        tb.generateImpliedEnd