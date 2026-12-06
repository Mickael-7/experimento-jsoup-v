private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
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

private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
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

private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
    final Token.EndTag endTag = t.asEndTag();
    final String name = endTag.normalName;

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
                if (tb.onStackNot(InBodyEndOtherErrors))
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
                if (tb.onStackNot(InBodyEndOtherErrors))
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

// inBodyEndTagAdoption() é agora mais fácil de ler
private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    for (int i = 0; i < 8; i++) {
        if (inBodyEndTagAdoptionIteration(t, tb)) {
            return true;
        }
    }
    return true;
}

private boolean inBodyEndTagAdoptionIteration(Token t, HtmlTreeBuilder tb) {
    if (isFormattingElement(t.asEndTag().normalName)) {
        if (isFormattingElementOnStack(tb, t.asEndTag().normalName)) {
            return removeFormattingElement(tb);
        }
        if (isFormattingElementInScope(tb, t.asEndTag().normalName)) {
            return closeFormattingElement(tb, t.asEndTag().normalName);
        }
    }
    return closeOtherEndTags(t, tb);
}

private boolean isFormattingElement(String name) {
    return Constants.InBodyEndAdoptionFormatters.contains(name);
}

private boolean isFormattingElementOnStack(HtmlTreeBuilder tb, String name) {
    return tb.currentElementIs(name) && !tb.isInActiveFormattingElements(tb.currentElement());
}

private boolean closeFormattingElement(HtmlTreeBuilder tb, String name) {
    tb.generateImpliedEndTags(name);
    if (!tb.currentElementIs(name))
        tb.error(this);
    tb.popStackToClose(name);
    return true;
}

private boolean removeFormattingElement(HtmlTreeBuilder tb) {
    while (tb.currentElement() != null && tb.currentElement() instanceof Element) {
        tb.pop();
    }
    tb.removeFromActiveFormattingElements(tb.currentElement());
    return true;
}

private boolean closeOtherEndTags(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName;
    if (inSorted(name, Constants.InBodyEndClosers)) {
        if (!tb.inScope(name)) {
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
    return true;
}

// anyOtherEndTag() agora é mais fácil de ler
private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    String name = t.asEndTag().normalName;
    if (inSorted(name, Constants.InBodyEndClosers)) {
        if (!tb.inScope(name)) {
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
            tb.clearFormattingElementsToLast