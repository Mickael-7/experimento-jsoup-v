/**
 * The Tree Builder's current state. Each state embodies the processing for the state, and transitions to other states.
 */
enum HtmlTreeBuilderState {
    // ...

    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processStartTag(t, tb);
        }
    },

    // ...

    InHead() {
        private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
            final String name;
            switch (t.type) {
                case Comment:
                    tb.insertCommentNode(t.asComment());
                    break;
                case Doctype:
                    tb.error(this);
                    break;
                case StartTag:
                    Token.StartTag startTag = t.asStartTag();
                    name = startTag.normalName();

                    if (name.equals("html")) {
                        return processHtml(t, tb);
                    } else if (inSorted(name, InHeadEmpty)) {
                        return processEmptyElement(t, tb);
                    } else if (name.equals("meta")) {
                        return processMeta(t, tb);
                    } else if (name.equals("title")) {
                        return processTitle(t, tb);
                    } else if (inSorted(name, InHeadRaw)) {
                        return processRaw(t, tb);
                    } else if (name.equals("noscript")) {
                        return processNoscript(t, tb);
                    } else if (name.equals("script")) {
                        return processScript(t, tb);
                    } else if (name.equals("template")) {
                        return processTemplate(t, tb);
                    } else if (name.equals("head")) {
                        tb.error(this);
                        return false;
                    } else if (name.equals("template")) {
                        return processTemplate(t, tb);
                    } else {
                        return anythingElse(t, tb);
                    }
                    break;
                case EndTag:
                    Token.EndTag endTag = t.asEndTag();
                    name = endTag.normalName();

                    if (name.equals("head")) {
                        tb.pop();
                        tb.transition(AfterHead);
                    } else if (inSorted(name, Constants.InHeadEnd)) {
                        return anythingElse(t, tb);
                    } else if (name.equals("template")) {
                        if (!tb.onStack(name)) {
                            tb.error(this);
                        } else {
                            tb.generateImpliedEndTags(true);
                            if (!tb.currentElementIs(name)) tb.error(this);
                            tb.popStackToClose(name);
                            tb.clearFormattingElementsToLastMarker();
                            tb.popTemplateMode();
                            tb.resetInsertionMode();
                        }
                    }
                    else {
                        tb.error(this);
                        return false;
                    }
                    break;
                default:
                    return anythingElse(t, tb);
            }
            return true;
        }

        private boolean processHtml(Token t, HtmlTreeBuilder tb) {
            return InBody.process(t, tb);
        }

        private boolean processEmptyElement(Token t, HtmlTreeBuilder tb) {
            return processStartTag(t, tb);
        }

        private boolean processMeta(Token t, HtmlTreeBuilder tb) {
            tb.insertElementFor(t.asStartTag());
            return true;
        }

        private boolean processTitle(Token t, HtmlTreeBuilder tb) {
            HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
            return true;
        }

        private boolean processRaw(Token t, HtmlTreeBuilder tb) {
            HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
            return true;
        }

        private boolean processNoscript(Token t, HtmlTreeBuilder tb) {
            tb.startNoscript(t.asStartTag());
            return true;
        }

        private boolean processScript(Token t, HtmlTreeBuilder tb) {
            HandleTextState(t.asStartTag(), tb, TokeniserState.ScriptData);
            return true;
        }

        private boolean processTemplate(Token t, HtmlTreeBuilder tb) {
            tb.insertElementFor(t.asStartTag());
            tb.transition(InHead);
            return true;
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            tb.processStartTag("head");
            return tb.process(t);
        }
    },

    // ...
}

private boolean processHtml(Token t, HtmlTreeBuilder tb) {
    return InBody.process(t, tb);
}

private boolean processEmptyElement(Token t, HtmlTreeBuilder tb) {
    return processStartTag(t, tb);
}

private boolean processMeta(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    return true;
}

private boolean processTitle(Token t, HtmlTreeBuilder tb) {
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processRaw(Token t, HtmlTreeBuilder tb) {
    HandleTextState(t.asStartTag(), tb, tb.tagFor(t.asStartTag()).textState());
    return true;
}

private boolean processNoscript(Token t, HtmlTreeBuilder tb) {
    tb.startNoscript(t.asStartTag());
    return true;
}

private boolean processScript(Token t, HtmlTreeBuilder tb) {
    HandleTextState(t.asStartTag(), tb, TokeniserState.ScriptData);
    return true;
}

private boolean processTemplate(Token t, HtmlTreeBuilder tb) {
    tb.insertElementFor(t.asStartTag());
    tb.transition(InHead);
    return true;
}

private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    tb.processStartTag("head");
    return tb.process(t);
}

@Override
boolean process(Token t, HtmlTreeBuilder tb) {
    switch (this) {
        case InHead:
            return processStartTag(t, tb);
        // ...
    }
    return true;
}

private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
    final String name;
    switch (t.type) {
        // ...
    }
    return true;
}