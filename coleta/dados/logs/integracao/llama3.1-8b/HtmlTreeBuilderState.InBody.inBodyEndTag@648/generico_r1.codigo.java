package org.jsoup.parser;

import org.jsoup.nodes.Element;

public enum HtmlTreeBuilderState {

    // ...

    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            // ...
        }
    };

    private static boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
        final Token.EndTag endTag = t.asEndTag();
        final String name = endTag.normalName();

        if (name.equals("template")) {
            tb.process(t, InHead);
            return true;
        }

        if (name.equals("sarcasm") || name.equals("span")) {
            return anyOtherEndTag(t, tb);
        }

        if (name.equals("li")) {
            if (!tb.inListItemScope(name)) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(name);
                if (!tb.currentElementIs(name))
                    tb.error(this);
                tb.popStackToClose(name);
            }
            return true;
        }

        if (name.equals("body")) {
            if (!tb.inScope("body")) {
                tb.error(this);
                return false;
            } else {
                if (tb.onStackNot(InBodyEndOtherErrors))
                    tb.error(this);
                tb.trackNodePosition(tb.getFromStack("body"), false); // track source position of close; body is left on stack, in case of trailers
                tb.transition(AfterBody);
            }
            return true;
        }

        if (name.equals("html")) {
            if (!tb.onStack("body")) {
                tb.error(this);
                return false; // ignore
            } else {
                if (tb.onStackNot(InBodyEndOtherErrors))
                    tb.error(this);
                tb.transition(AfterBody);
                return tb.process(t); // re-process
            }
        }

        if (name.equals("form")) {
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
            return true;
        }

        if (name.equals("p")) {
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
            return true;
        }

        if (name.equals("dd") || name.equals("dt")) {
            if (!tb.inScope(name)) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(name);
                if (!tb.currentElementIs(name))
                    tb.error(this);
                tb.popStackToClose(name);
            }
            return true;
        }

        if (name.equals("h1") || name.equals("h2") || name.equals("h3") || name.equals("h4") || name.equals("h5") || name.equals("h6")) {
            if (!tb.hasHeadingInScope()) {
                tb.error(this);
                return false;
            } else {
                tb.generateImpliedEndTags(name);
                if (!tb.currentElementIs(name))
                    tb.error(this);
                tb.popStackToClose(Constants.Headings);
            }
            return true;
        }

        if (name.equals("br")) {
            tb.error(this);
            tb.processStartTag("br");
            return false;
        }

        if (inSorted(name, InBodyEndAdoptionFormatters)) {
            return inBodyEndTagAdoption(t, tb);
        }

        if (inSorted(name, InBodyEndClosers)) {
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
            return true;
        }

        if (inSorted(name, InBodyStartApplets)) {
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
            return true;
        }

        return anyOtherEndTag(t, tb);
    }

    private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
        final String name = t.asEndTag().normalName;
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

    private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
        // ...

        tb.insertAdopted(lastNode, commonAncestor);
        // 4.18: Append all children of furthestBlock to the new element.
        replacement.appendChildren(furthestBlock.childNodes());
        // 4.19: Append that new element to furthestBlock.
        furthestBlock.appendChild(replacement);
        // 4.20: Replace formattingElement at the bookmark.
        tb.replaceFormattingElement(formatEl, replacement, bookmark);
        // 4.21: Remove formattingElement from the stack and insert the replacement immediately below furthestBlock.
        tb.removeFromStack(formatEl);
        tb.insertOnStackAfter(furthestBlock, replacement);
        return true;
    }
}

public class HtmlTreeBuilder {
    // ...

    private void inBodyEndTag(Token t, HtmlTreeBuilderState state) {
        state.inBodyEndTag(t, this);
    }
}

public class InBody {
    public boolean process(Token t, HtmlTreeBuilder tb) {
        // ...
        if (t.type == Token.TokenType.EndTag) {
            return tb.inBodyEndTag(t);
        }
        // ...
    }
}