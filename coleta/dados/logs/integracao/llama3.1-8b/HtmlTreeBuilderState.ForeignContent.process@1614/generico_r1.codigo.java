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
import org.jsoup.nodes.TreeBuilder;
import org.jsoup.nodes.TreeBuilderState;
import org.jsoup.nodes.TreeBuilderState.Constants;
import org.jsoup.nodes.TreeBuilderState.ForeignContent;
import org.jsoup.nodes.TreeBuilderState.InBody;
import org.jsoup.nodes.TreeBuilderState.InCell;
import org.jsoup.nodes.TreeBuilderState.InTable;
import org.jsoup.nodes.TreeBuilderState.Text;
import org.jsoup.internal.Normalizer;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.TreeBuilderState;

import java.util.ArrayList;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.*;

/**
 * The Tree Builder's current state. Each state embodies the processing for the state, and transitions to other states.
 */
enum HtmlTreeBuilderState {
    // ...

    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            processForeignContent(t, tb);
            return true;
        }
    };

    private boolean processForeignContent(Token t, HtmlTreeBuilder tb) {
        processForeignContentHelper(t, tb);
        return true;
    }

    private boolean processForeignContentHelper(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                Token.Character c = t.asCharacter();
                // nulls produce replacement text but do not disable a later frameset
                boolean disableFrameset = tb.framesetOk() && !StringUtil.isBlank(
                    c.hasNull ? c.getData().replace(nullString, "") : c.getData());
                tb.insertCharacterNode(c, true);
                if (disableFrameset) tb.framesetOk(false);
                break;
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                break;
            case StartTag:
                Token.StartTag start = t.asStartTag();
                if (StringUtil.in(start.normalName, InForeignToHtml))
                    return breakoutToHtml(t, tb);
                if (start.normalName.equals("font") && (
                    start.hasAttributeIgnoreCase("color")
                        || start.hasAttributeIgnoreCase("face")
                        || start.hasAttributeIgnoreCase("size")))
                    return breakoutToHtml(t, tb);

                // Any other start:
                String namespace = tb.currentElNs();
                tb.insertForeignElementFor(start, namespace);
                // (self-closing handled in insert)
                // if self-closing svg script -- level and execution elided

                // seemingly not in spec, but as browser behavior, get into ScriptData state for svg script; and allow custom data tags
                TokeniserState textState = tb.tagFor(start.tagName.value(), start.normalName, namespace, tb.settings).textState();
                if (textState != null) {
                    if (start.normalName.equals("script"))
                        tb.tokeniser.transition(TokeniserState.ScriptData);
                    else
                        tb.tokeniser.transition(textState);
                }

                break;

            case EndTag:
                Token.EndTag end = t.asEndTag();
                if (end.normalName.equals("br") || end.normalName.equals("p"))
                    return breakoutToHtml(t, tb);
                if (end.normalName.equals("script") && tb.currentElementIs("script", Parser.NamespaceSvg)) {
                    // script level and execution elided.
                    tb.pop();
                    return true;
                }

                // Any other end tag
                ArrayList<Element> stack = tb.getStack();
                if (stack.isEmpty())
                    Validate.wtf("Stack unexpectedly empty");
                int i = stack.size() - 1;
                Element el = stack.get(i);
                if (!el.nameIs(end.normalName))
                    tb.error(this);
                while (i != 0) {
                    if (el.nameIs(end.normalName)) {
                        tb.popStackToCloseAnyNamespace(el.normalName());
                        return true;
                    }
                    i--;
                    el = stack.get(i);
                    if (isHtmlEl(el)) {
                        return processAsHtml(t, tb);
                    }
                }
                break;

            case EOF:
                // won't come through here, but for completion:
                break;
            default:
                Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
        }
        return true;
    }

    private boolean processAsHtml(Token t, HtmlTreeBuilder tb) {
        return tb.state().process(t, tb);
    }

    private boolean breakoutToHtml(Token t, HtmlTreeBuilder tb) {
        // https://html.spec.whatwg.org/multipage/parsing.html#parsing-main-inforeign
        while (!tb.getStack().isEmpty()) {
            Element current = tb.currentElement();
            if (isHtmlEl(current)
                || HtmlTreeBuilder.isMathmlTextIntegration(current)
                || HtmlTreeBuilder.isHtmlIntegration(current))
                break;
            tb.pop();
        }
        return processAsHtml(t, tb);
    }

    private static void mergeAttributes(Token.StartTag source, Element dest) {
        if (!source.hasAttributes()) return;
        Attributes destAttrs = dest.attributes();
        source.finaliseAttributeRanges(source.treeBuilder.settings);
        for (Attribute attr : source.attributes) { // only iterates public attributes
            if (destAttrs.size() >= Token.Tag.MaxAttributes) break; // repeated html and body tags share the same limit as a single start tag
            if (!destAttrs.hasKey(attr.getKey())) {
                Range.AttributeRange range = attr.sourceRange(); // grab before its parent changes
                destAttrs.put(attr);
                NodeInternals.attributeRange(destAttrs, attr.getKey(), range);
            }
        }
    }

    private static final String nullString = String.valueOf('\u0000');

    private static boolean isWhitespace(Token t) {
        if (t.isCharacter()) {
            String data = t.asCharacter().getData();
            return StringUtil.isBlank(data);
        }
        return false;
    }

    /** Applies the frameset insertion rules to each character in the token. */
    private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        String data = character.getData();
        if (StringUtil.isBlank(data)) {
            tb.insertCharacterNode(character); // keep the token and its source range; no filtering needed
            return;
        }

        tb.error(state);
        String whitespace = data.replaceAll("[^\\t\\n\\f\\r ]", ""); // ignore text, but keep whitespace in the same token
        if (!whitespace.isEmpty()) {
            character.data(whitespace); // reuse the token to keep its source range
            tb.insertCharacterNode(character);
        }
    }

    /** Inserts a text element and switches the tokenizer and tree builder into their text states. */
    private static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
        if (state != null)
            tb.tokeniser.transition(state);
        tb.markInsertionMode();
        tb.transition(Text);
        tb.insertElementFor(startTag);
    }

    // lists of tags to search through
    static final class Constants {
        static final String[] InHeadEmpty = new String[]{"base", "basefont", "bgsound", "link"};
        static final String[] InHeadRaw = new String[]{"noframes", "style"};
        static final String[] InHeadEnd = new String[]{"body", "br", "html"};
        static final String[] AfterHeadBody = new String[]{"body", "br", "html"};
        static final String[] BeforeHtmlToHead = new String[]{"body", "br", "head", "html", };
        static final String[] InBodyStartToHead = new String[]{"base", "basefont", "bgsound", "link", "meta", "noframes", "script", "style", "template", "title"};
        static final String[] InBodyStartPClosers = new String[]{"address", "article", "aside", "blockquote", "center", "details", "dialog", "dir", "div", "dl",
            "fieldset", "figcaption", "figure", "footer", "header", "hgroup", "main", "menu", "nav", "ol",
            "p", "search", "section", "summary", "ul"};
        static final String[] Headings = new String[]{"h1", "h2", "h3", "h4", "h5", "h6"};
        static final String[] InBodyStartLiBreakers = new String[]{"address", "div", "p"};
        static final String[] DdDt = new String[]{"dd", "dt"};
        static final String[] InBodyStartApplets = new String[]{"applet", "marquee", "object"};
        static final String[] InBodyStartMedia = new String[]{"param", "source", "track"};
        static final String[] InBodyStartInputAttribs = new String[]{"action", "name", "prompt"};
        static final String[] InBodyStartDrop = new String[]{"caption", "col", "colgroup", "frame", "head", "tbody", "td", "tfoot", "th", "thead", "tr"};
        static final String[] InBodyEndClosers = new String[]{"address", "article", "aside", "blockquote", "button", "center", "details", "dialog