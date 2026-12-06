package org.jsoup.parser;

import org.jsoup.helper.Validate;
import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.CDataNode;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.NodeInternals;
import org.jsoup.nodes.ProcessingInstruction;
import org.jsoup.nodes.TextNode;
import org.jspecify.annotations.Nullable;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.jsoup.parser.HtmlTreeBuilderState.Constants.Headings;
import static org.jsoup.parser.HtmlTreeBuilderState.ForeignContent;
import static org.jsoup.parser.Parser.*;

/**
 * HTML Tree Builder; creates a DOM from Tokens.
 */
public class HtmlTreeBuilder extends TreeBuilder {
    static final String[] TagMathMlTextIntegration = new String[]{"mi", "mn", "mo", "ms", "mtext"};
    static final String[] TagSvgHtmlIntegration = new String[]{"desc", "foreignObject", "title"};
    static final String[] TagFormListed = {
        "button", "fieldset", "input", "keygen", "object", "output", "select", "textarea"
    };

    private HtmlTreeBuilderState state; // the current state
    private HtmlTreeBuilderState originalState; // original / marked state

    private boolean baseUriSetFromDoc;
    private @Nullable Element headElement; // the current head element
    private @Nullable FormElement formElement; // the current form element
    private @Nullable Element contextElement; // context copy and fragment output container; not on the stack
    private @Nullable Element fragmentRoot; // internal stack root; contextElement receives fragment nodes
    ArrayList<@Nullable Element> formattingElements; // active formatting elements and null scope markers
    private ArrayList<HtmlTreeBuilderState> tmplInsertMode; // stack of Template Insertion modes
    private @Nullable NoscriptState noscriptState; // active noscript island state
    private List<Token.Character> pendingTableCharacters; // chars in table to be shifted out
    private Token.EndTag emptyEnd; // reused empty end tag

    private boolean framesetOk; // if ok to go into frameset
    private boolean fosterInserts; // if next inserts should be fostered
    private boolean fragmentParsing; // if parsing a fragment of html

    @Override ParseSettings defaultSettings() {
        return ParseSettings.htmlDefault;
    }

    @Override
    HtmlTreeBuilder newInstance() {
        return new HtmlTreeBuilder();
    }

    @Override
    protected void initialiseParse(Reader input, String baseUri, Parser parser) {
        super.initialiseParse(input, baseUri, parser);

        // this is a bit mucky. todo - probably just create new parser objects to ensure all reset.
        state = HtmlTreeBuilderState.Initial;
        originalState = null;
        baseUriSetFromDoc = false;
        headElement = null;
        formElement = null;
        contextElement = null;
        fragmentRoot = null;
        formattingElements = new ArrayList<>();
        tmplInsertMode = new ArrayList<>();
        noscriptState = null;
        pendingTableCharacters = new ArrayList<>();
        emptyEnd = new Token.EndTag(this);
        framesetOk = true;
        fosterInserts = false;
        fragmentParsing = false;
    }

    @Override void initialiseParseFragment(@Nullable Element context) {
        // context may be null
        state = HtmlTreeBuilderState.Initial;
        fragmentParsing = true;

        if (context != null) {
            final String contextName = context.normalName();
            contextElement = new Element(context.tag(), baseUri);
            contextElement.attributes().addAll(context.attributes());
            if (context.ownerDocument() != null) // quirks setup:
                doc.quirksMode(context.ownerDocument().quirksMode());

            // initialise the tokeniser state
            Tag contextTag = contextElement.tag();
            boolean htmlContext = NamespaceHtml.equals(contextTag.namespace());
            TokeniserState contextState = contextTag.textState(); // style, xmp, title, textarea, etc; or custom
            if (contextState == null) contextState = TokeniserState.Data;

            switch (contextName) {
                case "script":
                    if (htmlContext) {
                        contextState = TokeniserState.ScriptData;
                    } else if (NamespaceSvg.equals(contextTag.namespace())) {
                        // svg script enters script data during document parsing, but fragments start in data so markup creates svg children
                        contextState = TokeniserState.Data;
                    }
                    break;
                case "plaintext":
                    if (htmlContext) contextState = TokeniserState.PLAINTEXT;
                    break;
                case "template":
                    if (htmlContext) {
                        contextState = TokeniserState.Data;
                        pushTemplateMode(HtmlTreeBuilderState.InTemplate);
                    }
                    break;
            }
            tokeniser.transition(contextState);
            fragmentRoot = new Element(tagFor("html", "html", NamespaceHtml, settings), baseUri);
            doc.appendChild(contextElement);
            push(fragmentRoot);
            resetInsertionMode();

            // setup form element to nearest form on context (up ancestor chain). ensures form controls are associated
            // with form correctly
            Element formSearch = context;
            while (formSearch != null) {
                if (formSearch instanceof FormElement) {
                    formElement = (FormElement) formSearch;
                    break;
                }
                formSearch = formSearch.parent();
            }

            if (htmlContext && contextName.equals("noscript")) enterNoscript(fragmentRoot);
        }
    }

    @Override List<Node> completeParseFragment() {
        return (contextElement != null ? contextElement : doc).childNodes();
    }

    /**
     Reads a token, separating leading whitespace in insertion modes that handle it separately.
     */
    @Override
    Token readToken() {
        // the spec processes Data characters individually; return leading whitespace first
        // so that the current insertion mode handles it, before following text takes another route
        if (noscriptState == null && useCurrentOrForeignInsert(tokeniser.charPending)) {
            switch (state) {
                case Initial:
                case BeforeHtml:
                case BeforeHead:
                case InHead:
                case AfterHead:
                case InColumnGroup:
                case AfterBody:
                case AfterAfterBody:
                case AfterAfterFrameset:
                    return tokeniser.readWhitespace();
            }
        }
        return tokeniser.read();
    }

    @Override
    protected boolean process(Token token) {
        if (noscriptState != null && state != HtmlTreeBuilderState.Text)
            return processNoscriptToken(token);
        HtmlTreeBuilderState dispatch = useCurrentOrForeignInsert(token) ? this.state : ForeignContent;
        return dispatch.process(token, this);
    }

    /**
     Handles tokens in a noscript island as plain contained markup. This diverges from the spec intentionally so that
     content is available in the DOM and round-trip serializable, but errant content won't change the parser's context
     (e.g. an `a` won't kick out of InHead).
     */
    private boolean processNoscriptToken(Token token) {
        switch (token.type) {
            case StartTag:
                return insertNoscriptStartTag(token.asStartTag());
            case EndTag:
                return closeNoscriptEndTag(token.asEndTag());
            case Comment:
                insertCommentNode(token.asComment());
                return true;
            case Character:
                Token.Character character = token.asCharacter();
                insertCharacterNode(character);
                if (!StringUtil.isBlank(character.getData()))
                    framesetOk(false);
                return true;
            case Doctype:
                error(state);
                return false;
            case EOF:
                error(state);
                endNoscript();
                return process(token);
            default:
                Validate.wtf("Unexpected state: " + token.type); // XmlDecl only in XmlTreeBuilder
                return false;
        }
    }

    /**
     Inserts a start tag inside a noscript island as plain markup.
     */
    private boolean insertNoscriptStartTag(Token.StartTag start) {
        TokeniserState textState = tagFor(start).textState();
        Element el = insertElementFor(start);
        if (textState != null) { // plaintext is intentionally not TagSet-driven and remains plain fallback markup.
            if (start.isSelfClosing()) {
                if (currentElement() == el)
                    pop();
            } else {
                tokeniser.transition(textState);
                markInsertionMode();
                transition(HtmlTreeBuilderState.Text);
            }
        }

        framesetOk(false);
        return true;
    }

    /**
     Closes an island element if it matches above the current noscript boundary.
     */
    private boolean closeNoscriptEndTag(Token.EndTag end) {
        String name = end.normalName();
        NoscriptState island = Validate.expectNotNull(noscriptState, "Bug: noscript end tag processed with no island state");
        if (name.equals("noscript") && island.boundary != fragmentRoot) {
            endNoscript();
            return true;
        }
        if (!inNoscriptScope(name)) {
            error(state);
            return false;
        }
        if (!currentElementIs(name))
            error(state);
        popStackToClose(name);
        return true;
    }

    boolean useCurrentOrForeignInsert(Token token) {
        return checkUseCurrentOrForeignInsert(token);
    }

    private boolean checkUseCurrentOrForeignInsert(Token token) {
        if (stack.isEmpty())
            return true;
        final Element el = adjustedCurrentElement();
        final String ns = el.tag().namespace();

        if (NamespaceHtml.equals(ns))
            return true;

        if (isMathmlTextIntegration