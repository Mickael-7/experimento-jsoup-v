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
import org.jsoup.nodes.TreeBuilderState.Constants;
import org.jsoup.nodes.TreeBuilderState.HtmlTreeBuilderState;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.internal.Normalizer.equalsIgnoreAsciiCase;
import static org.jsoup.internal.StringUtil.inSorted;
import static org.jsoup.parser.HtmlTreeBuilder.isHtmlEl;
import static org.jsoup.parser.HtmlTreeBuilder.isSpecial;
import static org.jsoup.parser.HtmlTreeBuilderState.Constants.*;

public enum HtmlTreeBuilderState {
    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                return true; // ignore whitespace until we get the first content
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.transition(Doctype);
            } else if (t.isStartTag()) {
                tb.transition(BeforeHtml);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },
    Doctype {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                tb.error(this);
                return false;
            } else {
                tb.transition(BeforeHtml);
            }
            return true;
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                tb.transition(InBody);
            } else if (t.isEndTag()) {
                tb.error(this);
                return false;
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                return inBodyStartTag(t, tb);
            } else if (t.isEndTag()) {
                return inBodyEndTag(t, tb);
            } else if (t.isEOF()) {
                tb.transition(ForeignContent);
            } else {
                tb.error(this);
                return false;
            }
            return true;
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            switch (t.type) {
                case Character:
                    Token.Character c = t.asCharacter();
                    tb.insertCharacterNode(c, true);
                    break;
                case Comment:
                    tb.insertCommentNode(t.asComment());
                    break;
                case Doctype:
                    tb.error(this);
                    break;
                case StartTag:
                    Token.StartTag startTag = t.asStartTag();
                    tb.insertForeignElementFor(startTag, tb.currentElNs());
                    break;
                case EndTag:
                    Token.EndTag endTag = t.asEndTag();
                    tb.popStackToCloseAnyNamespace(endTag.normalName());
                    break;
                case EOF:
                    break;
                default:
                    Validate.wtf("Unexpected state: " + t.type);
            }
            return true;
        }
    },
    Text {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter()) {
                tb.insertCharacterNode(t.asCharacter());
            } else if (t.isEOF()) {
                tb.error(this);
                tb.pop();
                tb.transition(tb.originalState());
            } else if (t.isEndTag()) {
                tb.pop();
                tb.transition(tb.originalState());
            }
            return true;
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isCharacter() && tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), Constants.InTableFoster)) {
                tb.resetPendingTableCharacters();
                tb.markInsertionMode();
                tb.transition(InTableText);
                return tb.process(t);
            } else if (t.isComment()) {
                tb.insertCommentNode(t.asComment());
                return true;
            } else if (t.isDoctype()) {
                tb.error(this);
                return false;
            } else if (t.isStartTag()) {
                Token.StartTag startTag = t.asStartTag();
                if (startTag.normalName().equals("caption")) {
                    tb.clearStackToTableContext();
                    tb.insertElementFor(startTag);
                    tb.transition(InCaption);
                } else if (startTag.normalName().equals("colgroup")) {
                    tb.clearStackToTableContext();
                    tb.insertElementFor(startTag);
                    tb.transition(InColumnGroup);
                } else if (startTag.normalName().equals("col")) {
                    tb.clearStackToTableContext();
                    tb.processStartTag("colgroup");
                    return tb.process(t);
                } else if (inSorted(startTag.normalName(), Constants.InTableToBody)) {
                    tb.clearStackToTableContext();
                    tb.insertElementFor(startTag);
                    tb.transition(InTableBody);
                } else if (startTag.normalName().equals("table")) {
                    tb.error(this);
                    tb.popStackToClose("table");
                    tb.resetInsertionMode();
                } else if (inSorted(startTag.normalName(), Constants.InTableToHead)) {
                    tb.process(t, InHead);
                } else if (startTag.normalName().equals("noscript")) {
                    tb.startNoscript(startTag);
                } else if (startTag.normalName().equals("input")) {
                    if (!(startTag.hasAttributes() && equalsIgnoreAsciiCase(startTag.attributes.get("type"), "hidden"))) {
                        return anythingElse(t, tb);
                    } else {
                        tb.insertEmptyElementFor(startTag);
                    }
                } else if (startTag.normalName().equals("form")) {
                    tb.error(this);
                    if (tb.getFormElement() != null && !tb.isParsingTemplateContents())
                        return false;
                    tb.insertFormElement(startTag, false);
                } else {
                    return anythingElse(t, tb);
                }
                return true;
            } else if (t.isEndTag()) {
                Token.EndTag endTag = t.asEndTag();
                if (endTag.normalName().equals("table")) {
                    tb.popStackToClose("table");
                    tb.resetInsertionMode();
                } else if (inSorted(endTag.normalName(), Constants.InTableEndErr)) {
                    tb.error(this);
                    return false;
                } else if (endTag.normalName().equals("template")) {
                    tb.process(t, InHead);
                } else {
                    return anythingElse(t, tb);
                }
                return true;
            } else if (t.isEOF()) {
                return tb.process(t, InBody);
            } else {
                return anythingElse(t, tb);
            }
            return true;
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            tb.error(this);
            tb.processWithFosterInserts(t);
            return true;
        }
    },
    InTableText {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.type == Token.TokenType.Character) {
                Token.Character c = t.asCharacter();
                c.normalizeNulls(false);
                if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
            } else {
                // insert gathered table text into the correct element:
                if (tb.getPendingTableCharacters().size() > 0) {
                    final Token og = tb.currentToken; // update current token, so we can track cursor pos correctly
                    for (Token.Character c : tb.getPendingTableCharacters()) {
                        tb.currentToken = c;
                        if (!isWhitespace(c)) {
                            // InTable anything else section:
                            tb.error(this);
                            tb.processWithFosterInserts(c);
                        } else
                            tb.insertCharacterNode(c);
                    }
                    tb.currentToken = og;
                    tb.resetPendingTableCharacters();
                }
                tb.transition(tb.originalState());
                return tb.process(t);
            }
            return true;
        }
    },
    InCaption {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isEndTag() && t.asEndTag().normalName().equals("caption")) {
                if (!tb.inTableScope("caption")) { // fragment case
                    tb.error(this);
                    return false;
                } else {
                    tb.generateImpliedEndTags();
                    if (!tb.currentElementIs("caption")) tb.error(this);
                    tb.popStackToClose("caption");
                    tb.clearFormattingElementsToLastMarker();
                    tb.transition(InTable);
                }
            } else if ((
                    t.isStartTag() && inSorted(t.asStartTag().normalName(), Constants.InCellCol) ||
                            t.isEndTag() && t.as