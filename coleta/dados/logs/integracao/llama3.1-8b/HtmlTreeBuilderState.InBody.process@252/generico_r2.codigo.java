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
import org.jspecify.annotations.Nullable;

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
    // ... existing states ...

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

            // ... existing logic ...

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

            // ... existing logic ...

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

        // ... existing methods ...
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

    // ... existing static methods ...
}

class HtmlTreeBuilder {
    // ... existing methods ...

    private boolean inBodyStartTag(Token t) {
        final Token.StartTag startTag = t.asStartTag();
        final String name = startTag.normalName();
        final ArrayList<Element> stack;
        Element el;

        // ... existing logic ...

        default:
            if (inSorted(name, Constants.InBodyStartToHead))
                return process(t, InHead);
            Tag tag = tagFor(startTag);
            TokeniserState textState = tag.textState();
            if (textState != null) {
                HandleTextState(startTag, this, textState);
            } else if (inSorted(name, Constants.InBodyStartPClosers)) {
                if (inButtonScope("p")) processEndTag("p");
                insertElementFor(startTag);
            } else if (inSorted(name, Constants.InBodyStartApplets)) {
                reconstructFormattingElements();
                insertElementFor(startTag);
                insertMarkerToFormattingElements();
                framesetOk(false);
            } else if (inSorted(name, Constants.InBodyStartMedia)) {
                insertEmptyElementFor(startTag);
            } else if (inSorted(name, Constants.InBodyStartDrop)) {
                error(this);
                return false;
            } else {
                reconstructFormattingElements();
                insertElementFor(startTag);
            }
        }
        return true;
    }

    private boolean inBodyEndTag(Token t) {
        final Token.EndTag endTag = t.asEndTag();
        final String name = endTag.normalName();

        // ... existing logic ...

        default:
            // todo - move rest to switch if desired
            if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
                return inBodyEndTagAdoption(t, this);
            } else if (inSorted(name, Constants.InBodyEndClosers)) {
                if (!inScope(name)) {
                    // nothing to close
                    error(this);
                    return false;
                } else {
                    generateImpliedEndTags();
                    if (!currentElementIs(name))
                        error(this);
                    popStackToClose(name);
                }
            } else if (inSorted(name, Constants.InBodyStartApplets)) {
                if (!inScope("name")) {
                    if (!inScope(name)) {
                        error(this);
                        return false;
                    }
                    generateImpliedEndTags();
                    if (!currentElementIs(name))
                        error(this);
                    popStackToClose(name);
                    clearFormattingElementsToLastMarker();
                }
            } else {
                return anyOtherEndTag(t);
            }
        }
        return true;
    }

    // ... existing methods ...
}