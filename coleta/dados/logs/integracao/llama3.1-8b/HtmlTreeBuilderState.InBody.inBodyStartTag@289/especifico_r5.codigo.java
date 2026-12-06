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
import org.jsoup.parser.HtmlTreeBuilderState.Constants;

import java.util.ArrayList;

public class HtmlTreeBuilderState {

    // ...

    enum HtmlTreeBuilderState {
        // ...

        InBody {
            @Override boolean process(Token t, HtmlTreeBuilder tb) {
                switch (t.type) {
                    case Character: {
                        Token.Character c = t.asCharacter();
                        c.normalizeNulls(false);
                        if (c.getData().isEmpty()) break;
                        boolean disableFrameset = tb.framesetOk() && !isWhitespace(c);
                        tb.reconstructFormattingElements();
                        tb.insertCharacterNode(c);
                        if (disableFrameset) tb.framesetOk(false);
                        break;
                    }
                    case Comment: {
                        tb.insertCommentNode(t.asComment());
                        break;
                    }
                    case Doctype: {
                        tb.error(this);
                        return false;
                    }
                    case StartTag:
                        return inBodyStartTag(t, tb);
                    case EndTag:
                        return inBodyEndTag(t, tb);
                    case EOF:
                        if (tb.templateModeSize() > 0)
                            return tb.process(t, InTemplate);
                        if (tb.onStackNot(InBodyEndOtherErrors))
                            tb.error(this);
                        // stop parsing
                        break;
                    default:
                        Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
                }
                return true;
            }

            private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
                final Token.StartTag startTag = t.asStartTag();
                final String name = startTag.normalName();
                final ArrayList<Element> stack;
                Element el;

                switch (name) {
                    case "a":
                        if (tb.getActiveFormattingElement("a") != null) {
                            tb.error(this);
                            tb.processEndTag("a");

                            // still on stack?
                            Element remainingA = tb.getFromStack("a");
                            if (remainingA != null) {
                                tb.removeFromActiveFormattingElements(remainingA);
                                tb.removeFromStack(remainingA);
                            }
                        }
                        tb.reconstructFormattingElements();
                        el = tb.insertElementFor(startTag);
                        tb.pushActiveFormattingElements(el);
                        break;
                    case "span":
                        // same as final else, but short circuits lots of checks
                        tb.reconstructFormattingElements();
                        tb.insertElementFor(startTag);
                        break;
                    case "li":
                        tb.framesetOk(false);
                        stack = tb.getStack();
                        for (int i = stack.size() - 1; i > 0; i--) {
                            el = stack.get(i);
                            if (el.nameIs("li")) {
                                tb.processEndTag("li");
                                break;
                            }
                            if (isSpecial(el) && !inSorted(el.normalName(), Constants.InBodyStartLiBreakers))
                                break;
                        }
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        tb.insertElementFor(startTag);
                        break;
                    case "html":
                        tb.error(this);
                        if (tb.onStack("template")) return false; // ignore
                        // otherwise, merge attributes onto real html (if present)
                        stack = tb.getStack();
                        if (stack.size() > 0) {
                            Element html = tb.getStack().get(0);
                            mergeAttributes(startTag, html);
                        }
                        break;
                    case "body":
                        tb.error(this);
                        stack = tb.getStack();
                        if (stack.size() < 2 || !stack.get(1).nameIs("body") || tb.onStack("template")) {
                            return false; // ignore
                        } else {
                            tb.framesetOk(false);
                            // will be on stack if this is a nested body. won't be if closed (which is a variance from spec, which leaves it on)
                            Element body = tb.getFromStack("body");
                            if (body != null) mergeAttributes(startTag, body);
                        }
                        break;
                    case "frameset":
                        tb.error(this);
                        stack = tb.getStack();
                        if (stack.size() < 2 || !stack.get(1).nameIs("body")) {
                            return false; // ignore
                        } else if (!tb.framesetOk()) {
                            return false; // ignore frameset
                        } else {
                            Element second = stack.get(1);
                            if (second.parent() != null)
                                second.remove();
                            // pop up to html element
                            while (stack.size() > 1)
                                stack.remove(stack.size() - 1);
                            tb.insertElementFor(startTag);
                            tb.transition(InFrameset);
                        }
                        break;
                    case "form":
                        if (tb.getFormElement() != null && !tb.isParsingTemplateContents()) {
                            tb.error(this);
                            return false;
                        }
                        if (tb.inButtonScope("p")) {
                            tb.closeElement("p");
                        }
                        tb.insertFormElement(startTag, true);
                        break;
                    case "plaintext":
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        tb.insertElementFor(startTag);
                        tb.tokeniser.transition(TokeniserState.PLAINTEXT); // once in, never gets out
                        break;
                    case "button":
                        if (tb.inButtonScope("button")) {
                            // close and reprocess
                            tb.error(this);
                            tb.processEndTag("button");
                            tb.process(startTag);
                        } else {
                            tb.reconstructFormattingElements();
                            tb.insertElementFor(startTag);
                            tb.framesetOk(false);
                        }
                        break;
                    case "nobr":
                        tb.reconstructFormattingElements();
                        if (tb.inScope("nobr")) {
                            tb.error(this);
                            tb.processEndTag("nobr");
                            tb.reconstructFormattingElements();
                        }
                        el = tb.insertElementFor(startTag);
                        tb.pushActiveFormattingElements(el);
                        break;
                    case "table":
                        if (tb.getDocument().quirksMode() != Document.QuirksMode.quirks && tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        tb.insertElementFor(startTag);
                        tb.framesetOk(false);
                        tb.transition(InTable);
                        break;
                    case "input":
                        if (tb.fragmentContextIs("select")) {
                            tb.error(this);
                            return false;
                        }
                        if (tb.inScope("select")) {
                            tb.error(this);
                            tb.popStackToClose("select");
                        }
                        tb.reconstructFormattingElements();
                        el = tb.insertEmptyElementFor(startTag);
                        if (!equalsIgnoreAsciiCase(el.attr("type"), "hidden"))
                            tb.framesetOk(false);
                        break;
                    case "hr":
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        if (tb.inScope("select")) {
                            tb.generateImpliedEndTags();
                            if (tb.inScope("option") || tb.inScope("optgroup"))
                                tb.error(this);
                        }
                        tb.insertEmptyElementFor(startTag);
                        tb.framesetOk(false);
                        break;
                    case "image":
                        if (tb.getFromStack("svg") == null)
                            return tb.process(startTag.name("img")); // change <image> to <img>, unless in svg
                        else
                            tb.insertElementFor(startTag);
                        break;
                    case "textarea":
                        tb.tokeniser.ignoreLeadingLf();
                        tb.framesetOk(false);
                        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                        break;
                    case "xmp":
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        tb.reconstructFormattingElements();
                        tb.framesetOk(false);
                        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                        break;
                    case "iframe":
                        tb.framesetOk(false);
                        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                        break;
                    case "noembed":
                        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                        break;
                    case "noscript":
                        tb.reconstructFormattingElements();
                        tb.startNoscript(startTag);
                        break;
                    case "select":
                        if (tb.fragmentContextIs("select")) {
                            tb.error(this);
                            return false;
                        }
                        if (tb.inScope("select")) {
                            tb.error(this);
                            tb.popStackToClose("select");
                            break;
                        }
                        tb.reconstructFormattingElements();
                        tb.insertElementFor(startTag);
                        tb.framesetOk(false);
                        break;
                    case "math":
                        tb.reconstructFormattingElements();
                        tb.insertForeignElementFor(startTag, Parser.NamespaceMathml);
                        break;
                    case "svg":
                        tb.reconstructFormattingElements();
                        tb.insertForeignElementFor(startTag, Parser.NamespaceSvg);
                        break;
                    // static final String[] Headings = new String[]{"h1", "h2", "h3", "h4", "h5", "h6"};
                    case "h1":
                    case "h2":
                    case "h3":
                    case "h4":
                    case "h5":
                    case "h6":
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.Headings)) {
                            tb.error(this);
                            tb.pop();
                        }
                        tb.insertElementFor(startTag);
                        break;
                    // static final String[] InBodyStartPreListing = new String[]{"listing", "pre"};
                    case "pre":
                    case "listing":
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        tb.insertElementFor(startTag);
                        tb.tokeniser.ignoreLeadingLf();
                        tb.framesetOk(false);
                        break;
                    // static final String[] DdDt = new String[]{"dd", "dt"};
                    case "dd":
                    case "dt":
                        tb.framesetOk(false);
                        stack = tb.getStack();
                        final int bottom = stack.size() - 1;
                        final int upper = bottom >= Constants.MaxStackScan ? bottom - Constants.MaxStackScan : 0;
                        for (int i = bottom; i >= upper; i--) {
                            el = stack.get(i);
                            if (inSorted(el.normalName(), Constants.DdDt)) {
                                tb.processEndTag(el.normalName());
                                break;
                            }
                            if (isSpecial(el) && !inSorted(el.normalName(), Constants.InBodyStartLiBreakers))
                                break;
                        }
                        if (tb.inButtonScope("p")) {
                            tb.processEndTag("p");
                        }
                        tb.insertElementFor(startTag);
                        break;

                    case "option":
                        if (tb.inScope("select")) {
                            tb.generateImpliedEndTags("optgroup");
                            if (tb.inScope("option"))
                                tb.error(this);
                        } else if (tb.currentElementIs("option")) {
                            tb.processEndTag("option");
                        }
                        tb.reconstructFormattingElements();
                        tb.insertElementFor(startTag);
                        break;

                    case "optgroup":
                        if (tb.inScope("select")) {
                            tb.generateImpliedEndTags();
                            if (tb.inScope("option") || tb.inScope("optgroup"))
                                tb.error(this);
                        } else if (tb.currentElementIs("option")) {
                            tb.processEndTag("option");
                        }
                        tb.reconstructFormattingElements();
                        tb.insertElementFor(startTag);
                        break;

                    case "rb":
                    case "rtc":
                        if (tb.inScope("ruby")) {
                            tb.generateImpliedEndTags();
                            if (!tb.currentElementIs("ruby"))
                                tb.error(this);
                        }
                        tb.insertElementFor(startTag);
                        break;

                    case "rp":
                    case "rt":
                        if (tb.inScope("ruby")) {
                            tb.generateImpliedEndTags("rtc");
                            if (!tb.currentElementIs("rtc") && !tb.currentElementIs("ruby"))
                                tb.error(this);
                        }
                        tb.insertElementFor(startTag);
                        break;

                    // InBodyStartEmptyFormatters:
                    case "area":
                    case "br":
                    case "embed":
                    case "img":
                    case "keygen":
                    case "wbr":
                        tb.reconstructFormattingElements();
                        tb.insertEmptyElementFor(startTag);
                        tb.framesetOk(false);
                        break;
                    // Formatters:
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
                        tb.reconstructFormattingElements();
                        el = tb.insertElementFor(startTag);
                        tb.pushActiveFormattingElements(el);
                        break;
                    default:
                        if (inSorted(name, Constants.InBodyStartToHead))
                            return tb.process(t, InHead);
                        Tag tag = tb.tagFor(startTag);
                        TokeniserState textState = tag.textState();
                        if (textState != null) {
                            HandleTextState(startTag, tb, textState);
                        } else if (inSorted(name, Constants.InBodyStartPClosers)) {
                            if (tb.inButtonScope("p")) tb.processEndTag("p");
                            tb.insertElementFor(startTag);
                        } else if (inSorted(name, Constants.InBodyStartApplets)) {
                            tb.reconstructFormattingElements();
                            tb.insertElementFor(startTag);
                            tb.insertMarkerToFormattingElements();
                            tb.framesetOk(false);
                        } else if (inSorted(name, Constants.InBodyStartMedia)) {
                            tb.insertEmptyElementFor(startTag);
                        } else if (inSorted(name, Constants.InBodyStartDrop)) {
                            tb.error(this);
                            return false;
                        } else {
                            tb.reconstructFormattingElements();
                            tb.insertElementFor(startTag);
                        }
                }
                return true;
            }

            private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
                final Token.EndTag endTag = t.asEndTag();
                final String name = endTag.normalName();

                switch (name) {
                    case "template":
                        tb.process(t, InHead);
                        break;
                    case "sarcasm": // *sigh*
                    case "span":
                        // same as final fall through, but saves short circuit
                        return anyOtherEndTag(t, tb);
                    case "li":
                        if (!tb.inListItemScope(name)) {
                            tb.error(this);
                            return false;
                        } else {
                            tb.generateImpliedEndTags(name);
                            if (!tb.currentElementIs(name))
                                tb.error(this);
                            tb.popStackToClose(name);
                        }
                        break;
                    case "body":
                        if (!tb.inScope("body")) {
                            tb.error(this);
                            return false;
                        } else {
                            if (tb.onStackNot(Constants.InBodyEndOtherErrors))
                                tb.error(this);
                            tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
                            tb.transition(AfterBody);
                        }
                        break;
                    case "html":
                        if (!tb.onStack("body")) {
                            tb.error(this);
                            return false; // ignore
                        } else {
                            if (tb.onStackNot(Constants.InBodyEndOtherErrors))
                                tb.error(this);
                            tb.transition(AfterBody);
                            return tb.process(t); // re-process
                        }

                    case "form":
                        if (!tb.isParsingTemplateContents()) {
                            Element currentForm = tb.getFormElement();
                            tb.setFormElement(null);
                            if (currentForm == null || !tb.inScope(name)) {
                                tb.error(this);
                                return false;
                            }
                            tb.generateImpliedEndTags();
                            if (!tb.currentElementIs(name))
                                tb.error(this);
                            // remove currentForm from stack. will shift anything under up.
                            tb.removeFromStack(currentForm);
                        } else { // template on stack
                            if (!tb.inScope(name)) {
                                tb.error(this);
                                return false;
                            }
                            tb.generateImpliedEndTags();
                            if (!tb.currentElementIs(name)) tb.error(this);
                            tb.popStackToClose(name);
                        }
                        break;
                    case "p":
                        if (!tb.inButtonScope(name)) {
                            tb.error(this);
                            tb.processStartTag(name); // if no p to close, creates an empty <p></p>
                            return tb.process(endTag);
                        } else {
                            tb.generateImpliedEndTags(name);
                            if (!tb.currentElementIs(name))
                                tb.error(this);
                            tb.popStackToClose(name);
                        }
                        break;
                    case "dd":
                    case "dt":
                        if (!tb.inScope(name)) {
                            tb.error(this);
                            return false;
                        } else {
                            tb.generateImpliedEndTags(name);
                            if (!tb.currentElementIs(name))
                                tb.error(this);
                            tb.popStackToClose(name);
                        }
                        break;
                    case "h1":
                    case "h2":
                    case "h3":
                    case "h4":
                    case "h5":
                    case "h6":
                        if (!tb.hasHeadingInScope()) {
                            tb.error(this);
                            return false;
                        } else {
                            tb.generateImpliedEndTags(name);
                            if (!tb.currentElementIs(name))
                                tb.error(this);
                            tb.popStackToClose(Constants.Headings);
                        }
                        break;
                    case "br":
                        tb.error(this);
                        tb.processStartTag("br");
                        return false;
                    default:
                        // todo - move rest to switch if desired
                        if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
                            return inBodyEndTagAdoption(t, tb);
                        } else if (inSorted(name, Constants.InBodyEndClosers)) {
                            if (!tb.inScope(name)) {
                                // nothing to close
                                tb.error(this);
                                return false;
                            } else {
                                tb.generateImpliedEndTags();
                                if (!tb.currentElementIs(name))
                                    tb.error(this);
                                tb.popStackToClose(name);
                            }
                        } else if (inSorted(name, Constants.InBodyStartApplets)) {
                            if (!tb.inScope("name")) {
                                if (!tb.inScope(name)) {
                                    tb.error(this);
                                    return false;
                                }
                                tb.generateImpliedEndTags();
                                if (!tb.currentElementIs(name))
                                    tb.error(this);
                                tb.popStackToClose(name);
                                tb.clearFormattingElementsToLastMarker();
                            }
                        } else {
                            return anyOtherEndTag(t, tb);
                        }
                }
                return true;
            }

            boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
                final String name = t.asEndTag().normalName; // case insensitive search - goal is to preserve output case, not for the parse to be case sensitive
                final ArrayList<Element> stack = tb.getStack();

                // deviate from spec slightly to speed when super deeply nested
                Element elFromStack = tb.getFromStack(name);
                if (elFromStack == null) {
                    tb.error(this);
                    return false;
                }

                for (int pos = stack.size() - 1; pos >= 0; pos--) {
                    Element node = stack.get(pos);
                    if (node.nameIs(name)) {
                        tb.generateImpliedEndTags(name);
                        if (!tb.currentElementIs(name))
                            tb.error(this);
                        tb.popStackToClose(name);
                        break;
                    } else {
                        if (isSpecial(node)) {
                            tb.error(this);
                            return false;
                        }
                    }
                }
                return true;
            }

            /** Repairs misnested formatting elements using the adoption agency algorithm. */
            private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
                // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
                // 1: Let subject be token's tag name.
                String subject = t.asEndTag().normalName;

                // 2: Pop a matching current node if it is not in the list of active formatting elements.
                if (tb.currentElementIs(subject) && !tb.isInActiveFormattingElements(tb.currentElement())) {
                    tb.pop();
                    return true;
                }

                // 3–4.2: Repeat up to eight times.
                for (int outer = 0; outer < 8; outer++) {
                    // 4.3: Find the last matching formattingElement after the last marker; otherwise handle any other end tag.
                    Element formatEl = tb.getActiveFormattingElement(subject);
                    if (formatEl == null)
                        return anyOtherEndTag(t, tb);

                    // 4.4: If formattingElement is not on the stack, remove it from the formatting list and return.
                    ArrayList<Element> stack = tb.getStack();
                    int formatPos = stack.lastIndexOf(formatEl);
                    if (formatPos == -1) {
                        tb.error(this);
                        tb.removeFromActiveFormattingElements(formatEl);
                        return true;
                    }
                    // 4.5: If formattingElement is not in scope, report a parse error and return.
                    if (!tb.inScope(formatEl)) {
                        tb.error(this);
                        return false;
                    }
                    // 4.6: If formattingElement is not the current node, report a parse error but continue.
                    if (tb.currentElement() != formatEl)
                        tb.error(this);

                    // 4.7: Let furthestBlock be the topmost special node below formattingElement.
                    Element furthestBlock = null;
                    int blockPos = formatPos + 1;
                    for (; blockPos < stack.size(); blockPos++) {
                        Element el = stack.get(blockPos);
                        if (isSpecial(el)) {
                            furthestBlock = el;
                            break;
                        }
                    }

                    // 4.8: Without a furthestBlock, pop through formattingElement, remove its formatting entry, and return.
                    if (furthestBlock == null) {
                        while (tb.currentElement() != formatEl)
                            tb.pop();
                        tb.pop();
                        tb.removeFromActiveFormattingElements(formatEl);
                        return true;
                    }

                    // 4.9: Let commonAncestor be the element immediately above formattingElement on the stack.
                    if (formatPos == 0) {
                        tb.error("No open parent element for misnested <%s>", formatEl.tagName());
                        return true;
                    }
                    Element commonAncestor = stack.get(formatPos - 1);

                    // 4.10: Let a bookmark note the position of formattingElement in the formatting list.
                    // initially it marks formatEl's slot; if moved in 4.13.7, it marks the gap after the new node, retaining the element keeps that position stable when earlier entries are removed
                    Element bookmark = formatEl;
                    Element lastNode = furthestBlock;
                    int inner = 0;

                    // 4.13: While true:
                    // walking backwards by index preserves the predecessor when the current entry is removed
                    for (int nodePos = blockPos - 1; ; nodePos--) {
                        // 4.13.1: Increment innerLoopCounter by 1.
                        inner++;
                        // 4.13.2: Let node be the element immediately above node in the stack.
                        if (nodePos < 0 || nodePos >= stack.size()) {
                            tb.error("Formatting element <%s> is no longer open during recovery", formatEl.tagName());
                            return true;
                        }
                        Element node = stack.get(nodePos);
                        // 4.13.3: If node is formattingElement, then break.
                        if (node == formatEl) break;

                        // 4.13.4: After three iterations, remove node from the formatting list if present.
                        if (inner > 3)
                            tb.removeFromActiveFormattingElements(node);
                        // 4.13.5: If node is not in the formatting list, remove it from the stack and continue.
                        if (!tb.isInActiveFormattingElements(node)) {
                            tb.removeFromStack(node);
                            continue;
                        }

                        // 4.13.6: Create a replacement for node and replace its entries in both lists.
                        Element replacement = tb.recreateElement(node);
                        tb.replaceActiveFormattingElement(node, replacement);
                        stack.set(nodePos, replacement);
                        node = replacement;

                        // 4.13.7: If lastNode is furthestBlock, move the bookmark to immediately after the new node.
                        if (lastNode == furthestBlock)
                            bookmark = node;
                        // 4.13.8: Append lastNode to node.
                        node.appendChild(lastNode);
                        // 4.13.9: Set lastNode to node.
                        lastNode = node;
                    }

                    // 4.14: Let (target, refNode) be the adjusted insertion location given (commonAncestor, null).
                    // steps 4.15–4.16 (remove lastNode, then insert if valid) are in insertAdopted
                    tb.insertAdopted(lastNode, commonAncestor);
                    // 4.17: Create a replacement for formattingElement, with furthestBlock as the intended parent.
                    Element replacement = tb.recreateElement(formatEl);
                    // 4.18: Append all children of furthestBlock to the new element.
                    replacement.appendChildren(furthestBlock.childNodes());
                    // 4.19: Append that new element to furthestBlock.
                    furthestBlock.appendChild(replacement);
                    // 4.20: Replace formattingElement at the bookmark.
                    tb.replaceFormattingElement(formatEl, replacement, bookmark);
                    // 4.21: Remove formattingElement from the stack and insert the replacement immediately below furthestBlock.
                    tb.removeFromStack(formatEl);
                    tb.insertOnStackAfter(furthestBlock, replacement);
                }
                return true;
            }
        };

        // ...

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

        abstract boolean process(Token t, HtmlTreeBuilder tb);

        private static boolean isWhitespace(Token t) {
            if (t.isCharacter()) {
                String data = t.asCharacter().getData();
                return StringUtil.isBlank(data);
            }
            return false;
        }

        // ...
    }

    // ...

    private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
        // Simplify the logic by breaking it down into smaller methods
        return processStartTag(t, tb);
    }

    private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
        final Token.StartTag startTag = t.asStartTag();
        final String name = startTag.normalName();

        switch (name) {
            case "a":
                // ...
                break;
            case "span":
                // ...
                break;
            case "li":
                // ...
                break;
            // ...
            default:
                // Handle the default case
                Tag tag = tb.tagFor(startTag);
                TokeniserState textState = tag.textState();
                if (textState != null) {
                    HandleTextState(startTag, tb, textState);
                } else if (inSorted(name, Constants.InBodyStartPClosers)) {
                    if (tb.inButtonScope("p")) tb.processEndTag("p");
                    tb.insertElementFor(startTag);
                } else if (inSorted(name, Constants.InBodyStartApplets)) {
                    tb.reconstructFormattingElements();
                    tb.insertElementFor(startTag);
                    tb.insertMarkerToFormattingElements();
                    tb.framesetOk(false);
                } else if (inSorted(name, Constants.InBodyStartMedia)) {
                    tb.insertEmptyElementFor(startTag);
                } else if (inSorted(name, Constants.InBodyStartDrop)) {
                    tb.error(this);
                    return false;
                } else {
                    tb.reconstructFormattingElements();
                    tb.insertElementFor(startTag);
                }
        }
        return true;
    }
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    final Token.StartTag startTag = t.asStartTag();
    final String name = startTag.normalName();

    if (inSorted(name, Constants.InBodyStartPClosers)) {
        return processStartTagPClosers(t, tb);
    } else if (inSorted(name, Constants.InBodyStartApplets)) {
        return processStartTagApplets(t, tb);
    } else if (inSorted(name, Constants.InBodyStartMedia)) {
        return processStartTagMedia(t, tb);
    } else if (inSorted(name, Constants.InBodyStartDrop)) {
        return processStartTagDrop(t, tb);
    } else {
        return processStartTagDefault(t, tb);
    }
}

private boolean processStartTagPClosers(Token t, HtmlTreeBuilder tb) {
    if (tb.inButtonScope("p")) tb.processEndTag("p");
    tb.insertElementFor(startTag);
    return true;
}

private boolean processStartTagApplets(Token t, HtmlTreeBuilder tb) {
    tb.reconstructFormattingElements();
    tb.insertElementFor(startTag);
    tb.insertMarkerToFormattingElements();
    tb.framesetOk(false);
    return true;
}

private boolean processStartTagMedia(Token t, HtmlTreeBuilder tb) {
    tb.insertEmptyElementFor(startTag);
    return true;
}

private boolean processStartTagDrop(Token t, HtmlTreeBuilder tb) {
    tb.error(this);
    return false;
}

private boolean processStartTagDefault(Token t, HtmlTreeBuilder tb) {
    Tag tag = tb.tagFor(startTag);
    TokeniserState textState = tag.textState();
    if (textState != null) {
        HandleTextState(startTag, tb, textState);
    } else {
        tb.reconstructFormattingElements();
        tb.insertElementFor(startTag);
    }
    return true;
}