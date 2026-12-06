enum HtmlTreeBuilderState {
    // ...
    InTableBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            final String name;
            switch (t.type) {
                case StartTag:
                    Token.StartTag startTag = t.asStartTag();
                    name = startTag.normalName();
                    if (name.equals("tr")) {
                        tb.clearStackToTableBodyContext();
                        tb.insertElementFor(startTag);
                        tb.transition(InRow);
                    } else if (inSorted(name, InCellNames)) {
                        tb.error(this);
                        tb.processStartTag("tr");
                        return tb.process(startTag);
                    } else if (inSorted(name, InTableBodyExit)) {
                        return exitTableBody(t, tb);
                    } else
                        return anythingElse(t, tb);
                    break;
                case EndTag:
                    Token.EndTag endTag = t.asEndTag();
                    name = endTag.normalName();
                    if (inSorted(name, InTableEndIgnore)) {
                        if (!tb.inTableScope(name)) {
                            tb.error(this);
                            return false;
                        } else {
                            tb.clearStackToTableBodyContext();
                            tb.pop();
                            tb.transition(InTable);
                        }
                    } else if (name.equals("table")) {
                        return exitTableBody(t, tb);
                    } else if (inSorted(name, InTableBodyEndIgnore)) {
                        tb.error(this);
                        return false;
                    } else
                        return anythingElse(t, tb);
                    break;
                default:
                    return anythingElse(t, tb);
            }
            return true;
        }

        private boolean exitTableBody(Token t, HtmlTreeBuilder tb) {
            if (!(tb.inTableScope("tbody") || tb.inTableScope("thead") || tb.inTableScope("tfoot"))) {
                // frag case
                tb.error(this);
                return false;
            }
            tb.clearStackToTableBodyContext();
            tb.processEndTag(tb.currentElement().normalName()); // tbody, tfoot, thead
            return tb.process(t);
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            return tb.process(t, InTable);
        }
    },
    // ...
}

class HtmlTreeBuilder {

    // ...

    private boolean processStartTag(String name) {
        return processToken(new Token.StartTag(name));
    }

    private boolean processEndTag(String name) {
        return processToken(new Token.EndTag(name));
    }

    private boolean processToken(Token t) {
        return state.process(t, this);
    }

    private boolean process(Token t, HtmlTreeBuilderState state) {
        return state.process(t, this);
    }

    private boolean process(Token t) {
        return process(t, state());
    }

    private boolean process(Token t, HtmlTreeBuilderState originalState) {
        return process(t, originalState);
    }

    private boolean anythingElse(Token t, HtmlTreeBuilderState state) {
        return state.anythingElse(t, this);
    }

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        return state.anythingElse(t, tb);
    }

    private boolean exitTableBody(Token t, HtmlTreeBuilder tb) {
        return InTableBody.exitTableBody(t, tb);
    }

    private boolean anythingElse(Token t, HtmlTreeBuilderState state) {
        return state.anythingElse(t, this);
    }

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        return state.anythingElse(t, tb);
    }

    private void error(HtmlTreeBuilderState state) {
        state.error(this);
    }
}

enum HtmlTreeBuilderState {
    // ...
    InTableBody {
        // ...
        private boolean exitTableBody(Token t, HtmlTreeBuilder tb) {
            // ...
            tb.clearStackToTableBodyContext();
            tb.processEndTag(tb.currentElement().normalName()); // tbody, tfoot, thead
            return tb.process(t);
        }
        // ...
    },
    // ...
}

class HtmlTreeBuilder {
    // ...

    private void clearStackToTableBodyContext() {
        while (true) {
            Element current = currentElement();
            if (current == null || current.nameIs("tbody") || current.nameIs("thead") || current.nameIs("tfoot")) {
                break;
            }
            pop();
        }
    }

    private void clearStackToTableRowContext() {
        while (true) {
            Element current = currentElement();
            if (current == null || current.nameIs("tr")) {
                break;
            }
            pop();
        }
    }

    private void clearStackToTableContext() {
        while (true) {
            Element current = currentElement();
            if (current == null || current.nameIs("table") || current.nameIs("tbody") || current.nameIs("thead") || current.nameIs("tfoot")) {
                break;
            }
            pop();
        }
    }
}

class HtmlTreeBuilder {
    // ...

    private boolean inTableScope(String name) {
        return inScope(name) && !isParsingTemplateContents();
    }

    private boolean inListItemScope(String name) {
        return inScope(name) && name.equals("li");
    }

    private boolean inScope(String name) {
        return inScope(name, null);
    }

    private boolean inScope(String name, String namespace) {
        if (namespace == null) {
            return isParsingTemplateContents() ? false : getStack().contains(name);
        } else {
            return getStack().contains(name + namespace);
        }
    }

    private boolean inActiveFormattingElements(Element el) {
        return getStack().contains(el);
    }

    private boolean isInActiveFormattingElements(Element el) {
        return getActiveFormattingElement(el) != null;
    }

    private Element getActiveFormattingElement(String name) {
        return getActiveFormattingElement(name, null);
    }

    private Element getActiveFormattingElement(String name, String namespace) {
        if (namespace == null) {
            return getActiveFormattingElement(getStack().get(getStack().size() - 1), name);
        } else {
            return getActiveFormattingElement(getStack().get(getStack().size() - 1), name + namespace);
        }
    }

    private Element getActiveFormattingElement(Element current, String name) {
        if (current == null) {
            return null;
        }
        if (current.nameIs(name)) {
            return current;
        }
        return getActiveFormattingElement(current.parent(), name);
    }

    private void pushActiveFormattingElements(Element el) {
        getStack().add(el);
    }

    private void removeFromActiveFormattingElements(Element el) {
        getStack().remove(el);
    }

    private void replaceActiveFormattingElement(Element oldEl, Element newEl) {
        int index = getStack().indexOf(oldEl);
        if (index != -1) {
            getStack().set(index, newEl);
        }
    }

    private void setFormElement(Element form) {
        formElement = form;
    }

    private void setHeadElement(Element head) {
        headElement = head;
    }

    private void setTemplateMode(HtmlTreeBuilderState state) {
        templateMode = state;
    }

    private void pushTemplateMode(HtmlTreeBuilderState state) {
        templateModes.add(state);
    }

    private void popTemplateMode() {
        if (!templateModes.isEmpty()) {
            setTemplateMode(templateModes.remove(templateModes.size() - 1));
        }
    }

    private void maybeSetBaseUri(Element el) {
        if (el.hasAttr("href")) {
            setBaseUri(el.attr("href"));
        }
    }
}

class HtmlTreeBuilder {
    // ...

    private void processStartTag(String name) {
        if (name.equals("template")) {
            startTemplate();
        } else if (name.equals("frameset")) {
            startFrameset();
        } else if (name.equals("html")) {
            startHtml();
        } else if (name.equals("head")) {
            startHead();
        } else if (name.equals("body")) {
            startBody();
        } else if (name.equals("table")) {
            startTable();
        } else if (name.equals("tr")) {
            startRow();
        } else if (name.equals("td")) {
            startCell();
        } else if (name.equals("th")) {
            startCell();
        } else if (name.equals("col")) {
            startColumn();
        } else if (name.equals("colgroup")) {
            startColumnGroup();
        } else if (name.equals("tbody")) {
            startTbody();
        } else if (name.equals("tfoot")) {
            startTfoot();
        } else if (name.equals("thead")) {
            startThead();
        } else if (name.equals("iframe")) {
            startIframe();
        } else if (name.equals("script")) {
            startScript();
        } else if (name.equals("style")) {
            startStyle();
        } else if (name.equals("noscript")) {
            startNoscript();
        } else if (name.equals("meta")) {
            startMeta();
        } else if (name.equals("base")) {
            startBase();
        } else if (name.equals("link")) {
            startLink();
        } else if (name.equals("embed")) {
            startEmbed();
        } else if (name.equals("object")) {
            startObject();
        } else if (name.equals("param")) {
            startParam();
        } else if (name.equals("source")) {
            startSource();
        } else if (name.equals("track")) {
            startTrack();
        } else if (name.equals("canvas")) {
            startCanvas();
        } else if (