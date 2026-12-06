public enum HtmlTreeBuilderState {
    // ...

    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            // ...
            switch (t.type) {
                case Character: {
                    // ...
                    break;
                }
                case Comment: {
                    // ...
                    break;
                }
                case Doctype: {
                    // ...
                    break;
                }
                case StartTag:
                    return inBodyStartTag(t, tb);
                case EndTag:
                    return inBodyEndTag(t, tb);
                // ...
            }
            return true;
        }

        private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
            // ...
        }

        private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
            // ...
            switch (name) {
                case "template":
                    // ...
                    break;
                case "sarcasm": // *sigh*
                case "span":
                    // ...
                    break;
                case "li":
                    // ...
                    break;
                case "body":
                    // ...
                    break;
                case "html":
                    // ...
                    break;
                case "form":
                    // ...
                    break;
                case "p":
                    // ...
                    break;
                case "dd":
                case "dt":
                    // ...
                    break;
                case "h1":
                case "h2":
                case "h3":
                case "h4":
                case "h5":
                case "h6":
                    // ...
                    break;
                case "br":
                    // ...
                    break;
                default:
                    // ...
                    if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
                        return inBodyEndTagAdoption(t, tb);
                    } else if (inSorted(name, Constants.InBodyEndClosers)) {
                        // ...
                    } else {
                        return anyOtherEndTag(t, tb);
                    }
            }
            return true;
        }

        private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
            // ...
            for (int outer = 0; outer < 8; outer++) {
                // ...
                for (int nodePos = blockPos - 1; ; nodePos--) {
                    // ...
                    if (inner > 3)
                        tb.removeFromActiveFormattingElements(node);
                    // ...
                    Element replacement = tb.recreateElement(node);
                    tb.replaceActiveFormattingElement(node, replacement);
                    stack.set(nodePos, replacement);
                    node = replacement;

                    // ...
                    tb.insertAdopted(lastNode, commonAncestor);
                    // ...
                    tb.replaceFormattingElement(formatEl, replacement, bookmark);
                    // ...
                }
            }
            return true;
        }

        private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
            // ...
            for (int pos = stack.size() - 1; pos >= 0; pos--) {
                // ...
            }
            return true;
        }
    }
}

public class HtmlTreeBuilder {
    // ...

    public boolean process(Token t) {
        if (state == InBody) {
            return inBodyProcess(t, this);
        } else {
            return state.process(t, this);
        }
    }

    private boolean inBodyProcess(Token t, HtmlTreeBuilder tb) {
        // ...
        switch (t.type) {
            case Character: {
                // ...
                break;
            }
            case Comment: {
                // ...
                break;
            }
            case Doctype: {
                // ...
                break;
            }
            case StartTag:
                return inBodyStartTag(t, tb);
            case EndTag:
                return inBodyEndTag(t, tb);
            // ...
        }
        return true;
    }

    private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
        // ...
        switch (name) {
            case "template":
                // ...
                break;
            case "sarcasm": // *sigh*
            case "span":
                // ...
                break;
            case "li":
                // ...
                break;
            case "body":
                // ...
                break;
            case "html":
                // ...
                break;
            case "form":
                // ...
                break;
            case "p":
                // ...
                break;
            case "dd":
            case "dt":
                // ...
                break;
            case "h1":
            case "h2":
            case "h3":
            case "h4":
            case "h5":
            case "h6":
                // ...
                break;
            case "br":
                // ...
                break;
            default:
                // ...
                if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
                    return inBodyEndTagAdoption(t, tb);
                } else if (inSorted(name, Constants.InBodyEndClosers)) {
                    // ...
                } else {
                    return anyOtherEndTag(t, tb);
                }
        }
        return true;
    }

    private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
        // ...
        for (int outer = 0; outer < 8; outer++) {
            // ...
            for (int nodePos = blockPos - 1; ; nodePos--) {
                // ...
                if (inner > 3)
                    tb.removeFromActiveFormattingElements(node);
                // ...
                Element replacement = tb.recreateElement(node);
                tb.replaceActiveFormattingElement(node, replacement);
                stack.set(nodePos, replacement);
                node = replacement;

                // ...
                tb.insertAdopted(lastNode, commonAncestor);
                // ...
                tb.replaceFormattingElement(formatEl, replacement, bookmark);
                // ...
            }
        }
        return true;
    }

    private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
        // ...
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            // ...
        }
        return true;
    }

    private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
        // ...
    }

    private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
        // ...
    }
}

public class InBodyEndTagAdoption {
    public boolean process(Token t, HtmlTreeBuilder tb) {
        // ...
        return tb.inBodyEndTagAdoption(t, tb);
    }
}

private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
    // ...

    // 4.13: While true:
    for (int outer = 0; outer < 8; outer++) {
        // 4.13.1: Increment innerLoopCounter by 1.
        inner++;
        // 4.13.2: Let node be the element immediately above node in the stack.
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
    return true;
}

public class InBodyEndTagAdoption {
    public boolean process(Token t, HtmlTreeBuilder tb) {
        HtmlTreeBuilderState state = HtmlTreeBuilderState.InBody;
        return state.inBodyEndTagAdoption(t, tb);
    }
}

public class HtmlTreeBuilder {
    public boolean process(Token t) {
        if (state == HtmlTreeBuilderState.InBody) {
            return inBodyProcess(t, this);
        } else {
            return state.process(t, this);
        }
    }

    private boolean inBodyProcess(Token t, HtmlTreeBuilder tb) {
        // ...
        return true;
    }
}

public enum HtmlTreeBuilderState {
    // ...

    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            // ...
            switch (t.type) {
                case Character: {
                    // ...
                    break;
                }
                case Comment: {
                    // ...
                    break;
                }
                case Doctype: {
                    // ...
                    break;
                }
                case StartTag:
                    return inBodyStartTag(t, tb);
                case EndTag:
                    return inBodyEndTag(t, tb);
                // ...
            }
            return true;
        }

        private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
            // ...
        }

        private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
            // ...
            switch (name) {
                case "template":
                    // ...
                    break;
                case "sarcasm": // *sigh*
                case "span":
                    // ...
                    break;
                case "li":
                    // ...
                    break;
                case "body":
                    // ...
                    break;
                case "html":
                    // ...
                    break;
                case "form":
                    // ...
                    break;
                case "p":
                    // ...
                    break;
                case "dd":
                case "dt":
                    // ...
                    break;
                case "h1":
                case "h2":
                case "h3":
                case "h4":
                case "h5":
                case "h6":
                    // ...
                    break;
                case "br":
                    // ...
                    break;
                default:
                    // ...
                    if (inSorted(name, Constants.InBodyEndAdoptionFormatters)) {
                        return inBodyEndTagAdoption(t, tb);
                    } else if (inSorted(name, Constants.InBodyEndClosers)) {
                        // ...
                    } else {
                        return anyOtherEndTag(t, tb);
                    }
            }
            return true;
        }

        private boolean inBodyEndTagAdoption(Token t, HtmlTreeBuilder tb) {
            // ...
            for (int outer = 0; outer < 8; outer++) {
                // ...
                for (int nodePos = blockPos - 1; ; nodePos--) {
                    // ...
                    if (inner > 3)
                        tb.removeFromActiveFormattingElements(node);
                    // ...
                    Element replacement = tb.recreateElement(node);
                    tb.replaceActiveFormattingElement(node, replacement);
                    stack.set(nodePos, replacement);
                    node = replacement;

                    // ...
                    tb.insertAdopted(lastNode, commonAncestor);
                    // ...
                    tb.replaceFormattingElement(formatEl, replacement, bookmark);
                    // ...
                }
            }
            return true;
        }

        private boolean anyOtherEndTag(Token t, HtmlTreeBuilder tb) {
            // ...
            for (int pos = stack.size() - 1; pos >= 0; pos--) {
                // ...
            }
            return true;
        }
    }
}

public class HtmlTreeBuilder {
    public boolean process(Token t) {
        if (state == HtmlTreeBuilderState.InBody) {
            return inBodyProcess(t, this);
        } else {
            return state.process(t, this);
        }
    }

    private boolean inBodyProcess(Token t, HtmlTreeBuilder tb) {
        // ...
        return true;
    }
}

public class InBodyEndTagAdoption {
    public boolean process(Token t, HtmlTreeBuilder tb) {
        HtmlTreeBuilderState state = HtmlTreeBuilderState.InBody;
        return state.inBodyEndTagAdoption(t, tb);
    }
}

public class HtmlTreeBuilder {
    public boolean process(Token t) {
        if (state == HtmlTreeBuilderState.InBody) {
            return inBodyProcess(t, this);
        } else {
            return state.process(t, this);
        }
    }

    private boolean inBodyProcess(Token t, HtmlTreeBuilder tb) {
        // ...
        return true;
    }
}

public enum HtmlTreeBuilderState {
    // ...

    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            // ...
            switch (t.type) {
                case Character: {
                    // ...
                    break;
                }
                case Comment: {
                    // ...
                    break;
                }
                case Doctype: {
                    // ...
                    break;
                }
                case StartTag:
                    return inBodyStartTag(t, tb);
                case EndTag:
                    return inBodyEndTag(t, tb);
                // ...
            }
            return true;
        }

        private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
            // ...
        }

        private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
            // ...
            switch (name) {
                case "template":
                    // ...
                    break;
                case "sarcasm": // *sigh*
                case "span":
                    // ...
                    break;
                case "li":
                    // ...
                    break;
                case "body":
                    // ...
                    break;
                case "html":
                    // ...
                    break;
                case "form":
                    // ...
                    break;
                case "p":
                    // ...
                    break;
                case "dd":
                case "dt":
                    // ...
                    break;
                case "h1":
                case "h2":
                case "h3