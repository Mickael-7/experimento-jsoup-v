enum HtmlTreeBuilderState {
    // ...

    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            // ...
        }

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

                // 4.9: Let (target, refNode) be the adjusted insertion location given (commonAncestor, null).
                // steps 4.15–4.16 (remove lastNode, then insert if valid) are in insertAdopted
                tb.insertAdopted(furthestBlock, stack.get(formatPos - 1));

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
                tb.insertAdopted(lastNode, stack.get(formatPos - 1));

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

        private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
            // ...
            if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
                return inBodyEndTagAdoption(t, tb);
            } else {
                return anyOtherEndTag(t, tb);
            }
        }
    }

    // ...

    private static final String[] InBodyEndAdoptionFormatters = new String[]{"a", "b", "big", "code", "em", "font", "i", "nobr", "s", "small", "strike", "strong", "tt", "u"};

    private static boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
        // ...
    }
}

private static boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    // Extract the tag name from the token.
    String subject = t.asEndTag().normalName;

    // Extract the current element from the stack.
    Element currentElement = tb.currentElement();

    // Check if the current element is the same as the subject.
    if (currentElement != null && currentElement.normalName().equals(subject)) {
        // If it is, pop the current element from the stack.
        tb.pop();
        return true;
    }

    // Extract the active formatting elements from the stack.
    ArrayList<Element> activeFormattingElements = tb.getActiveFormattingElements();

    // Find the last matching formatting element after the last marker.
    Element formatEl = activeFormattingElements.isEmpty() ? null : activeFormattingElements.get(activeFormattingElements.size() - 1);

    // If no formatting element is found, handle any other end tag.
    if (formatEl == null) {
        return anyOtherEndTag(t, tb);
    }

    // Check if the formatting element is not on the stack.
    if (!tb.getStack().contains(formatEl)) {
        // If it's not, remove it from the formatting list.
        tb.removeFromActiveFormattingElements(formatEl);
        return true;
    }

    // Check if the formatting element is not in scope.
    if (!tb.inScope(formatEl)) {
        // If it's not, report a parse error and return.
        tb.error(this);
        return false;
    }

    // Check if the formatting element is not the current node.
    if (tb.currentElement() != formatEl) {
        // If it's not, report a parse error but continue.
        tb.error(this);
    }

    // Find the topmost special node below the formatting element.
    Element furthestBlock = null;
    int blockPos = activeFormattingElements.size() - 1;
    for (; blockPos >= 0; blockPos--) {
        Element el = activeFormattingElements.get(blockPos);
        if (isSpecial(el)) {
            furthestBlock = el;
            break;
        }
    }

    // If no special node is found, pop through the formatting element, remove its formatting entry, and return.
    if (furthestBlock == null) {
        while (tb.currentElement() != formatEl) {
            tb.pop();
        }
        tb.pop();
        tb.removeFromActiveFormattingElements(formatEl);
        return true;
    }

    // Find the element immediately above the formatting element on the stack.
    Element commonAncestor = blockPos > 0 ? activeFormattingElements.get(blockPos - 1) : null;

    // Insert the adopted element into the stack.
    tb.insertAdopted(furthestBlock, commonAncestor);

    // Create a replacement for the formatting element, with the furthest block as the intended parent.
    Element replacement = tb.recreateElement(formatEl);

    // Append all children of the furthest block to the new element.
    replacement.appendChildren(furthestBlock.childNodes());

    // Append the new element to the furthest block.
    furthestBlock.appendChild(replacement);

    // Replace the formatting element at the bookmark.
    tb.replaceFormattingElement(formatEl, replacement, formatEl);

    // Remove the formatting element from the stack and insert the replacement immediately below the furthest block.
    tb.removeFromStack(formatEl);
    tb.insertOnStackAfter(furthestBlock, replacement);

    return true;
}

private static boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
    // Extract the tag name from the token.
    String name = t.asEndTag().normalName;

    // Extract the stack from the tree builder.
    ArrayList<Element> stack = tb.getStack();

    // Find the last matching element in the stack.
    Element elFromStack = tb.getFromStack(name);
    if (elFromStack == null) {
        // If no matching element is found, report a parse error and return.
        tb.error(this);
        return false;
    }

    // Find the topmost special node below the matching element.
    Element furthestBlock = null;
    int blockPos = stack.size() - 1;
    for (; blockPos >= 0; blockPos--) {
        Element el = stack.get(blockPos);
        if (isSpecial(el)) {
            furthestBlock = el;
            break;
        }
    }

    // If no special node is found, pop through the matching element, and return.
    if (furthestBlock == null) {
        while (tb.currentElement() != elFromStack) {
            tb.pop();
        }
        tb.pop();
        return true;
    }

    // Find the element immediately above the matching element on the stack.
    Element commonAncestor = blockPos > 0 ? stack.get(blockPos - 1) : null;

    // Insert the adopted element into the stack.
    tb.insertAdopted(furthestBlock, commonAncestor);

    // Create a replacement for the matching element, with the furthest block as the intended parent.
    Element replacement = tb.recreateElement(elFromStack);

    // Append all children of the furthest block to the new element.
    replacement.appendChildren(furthestBlock.childNodes());

    // Append the new element to the furthest block.
    furthestBlock.appendChild(replacement);

    // Replace the matching element at the bookmark.
    tb.replaceFormattingElement(elFromStack, replacement, elFromStack);

    // Remove the matching element from the stack and insert the replacement immediately below the furthest block.
    tb.removeFromStack(elFromStack);
    tb.insertOnStackAfter(furthestBlock, replacement);

    return true;
}