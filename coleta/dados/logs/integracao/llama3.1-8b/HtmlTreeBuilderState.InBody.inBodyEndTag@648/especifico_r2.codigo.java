public class HtmlTreeBuilderState {
    // ...

    private boolean inBodyStartTagAdoption(Token t, HtmlTreeBuilder tb) {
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

            // 4.9: Let (target, refNode) be the adjusted insertion location given (commonAncestor, null).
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

    private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
        return inBodyStartTagAdoption(t, tb);
    }

    // ...

    private boolean inBodyEndTagAdoptionHelper(Token t, HtmlTreeBuilder tb, String name) {
        // https://html.spec.whatwg.org/multipage/parsing.html#adoption-agency-algorithm
        // 1: Let subject be token's tag name.
        String subject = name;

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

            // 4.9: Let (target, refNode) be the adjusted insertion location given (commonAncestor, null).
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

    private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
        final String name = t.asEndTag().normalName;

        switch (name) {
            case "template":
                return inBodyEndTagAdoptionHelper(t, tb, name);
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
                    return inBodyEndTagAdoptionHelper(t, tb, name);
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
                            tb.error