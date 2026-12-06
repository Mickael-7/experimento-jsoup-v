enum HtmlTreeBuilderState {
    // ...

    AfterHtml {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return afterHtmlProcess(t, tb);
        }
    };

    private boolean afterHtmlProcess(Token t, HtmlTreeBuilder tb) {
        if (t.isCharacter()) {
            return processCharacter(t, tb);
        } else if (t.isComment()) {
            return processComment(t, tb);
        } else if (t.isDoctype()) {
            return processDoctype(t, tb);
        } else if (t.isStartTag()) {
            return processStartTag(t, tb);
        } else if (t.isEndTag()) {
            return processEndTag(t, tb);
        } else if (t.isEOF()) {
            return processEOF(t, tb);
        } else {
            tb.error(this);
            return false;
        }
    }

    private boolean processCharacter(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter());
            return true;
        } else {
            tb.error(this);
            return false;
        }
    }

    private boolean processComment(Token t, HtmlTreeBuilder tb) {
        tb.insertCommentNode(t.asComment());
        return true;
    }

    private boolean processDoctype(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        return false;
    }

    private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
        if (t.asStartTag().normalName().equals("html")) {
            return tb.process(t, InBody);
        } else {
            tb.error(this);
            return false;
        }
    }

    private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
        if (t.asEndTag().normalName().equals("html")) {
            if (tb.isFragmentParsing()) {
                tb.error(this);
                return false;
            } else {
                tb.transition(AfterAfterBody);
            }
        } else {
            tb.error(this);
            return false;
        }
    }

    private boolean processEOF(Token t, HtmlTreeBuilder tb) {
        return true;
    }
}

enum HtmlTreeBuilderState {
    // ...

    BeforeHtml {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (t.isDoctype()) {
                return processDoctype(t, tb);
            } else if (t.isComment()) {
                return processComment(t, tb);
            } else if (isWhitespace(t)) {
                return processWhitespace(t, tb);
            } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
                return tb.process(t, BeforeHead);
            } else if (t.isEndTag() && inSorted(t.asEndTag().normalName(), BeforeHtmlToHead)) {
                return processEndTag(t, tb);
            } else {
                return anythingElse(t, tb);
            }
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            tb.error(this);
            tb.processStartTag("html");
            return tb.process(t);
        }
    },
    // ...
}

enum HtmlTreeBuilderState {
    // ...

    InHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter());
                return true;
            } else {
                final String name;
                switch (t.type) {
                    case Comment:
                        tb.insertCommentNode(t.asComment());
                        break;
                    case Doctype:
                        tb.error(this);
                        return false;
                    case StartTag:
                        Token.StartTag startTag = t.asStartTag();
                        name = startTag.normalName();
                        if (name.equals("html")) {
                            return tb.process(t, InBody);
                        } else if (inSorted(name, InHeadEmpty)) {
                            return processEmptyTag(t, tb);
                        } else if (name.equals("meta")) {
                            return processMetaTag(t, tb);
                        } else if (name.equals("title")) {
                            return processTitleTag(t, tb);
                        } else if (inSorted(name, InHeadRaw)) {
                            return processRawTag(t, tb);
                        } else if (name.equals("noscript")) {
                            return processNoscriptTag(t, tb);
                        } else if (name.equals("script")) {
                            return processScriptTag(t, tb);
                        } else if (name.equals("head")) {
                            tb.error(this);
                            return false;
                        } else if (name.equals("template")) {
                            return processTemplateTag(t, tb);
                        } else {
                            return anythingElse(t, tb);
                        }
                        break;
                    case EndTag:
                        Token.EndTag endTag = t.asEndTag();
                        name = endTag.normalName();
                        if (name.equals("head")) {
                            return processHeadEndTag(t, tb);
                        } else if (inSorted(name, InHeadEnd)) {
                            return anythingElse(t, tb);
                        } else if (name.equals("template")) {
                            return processTemplateEndTag(t, tb);
                        } else {
                            tb.error(this);
                            return false;
                        }
                        break;
                    default:
                        return anythingElse(t, tb);
                }
                return true;
            }
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            tb.processStartTag("head");
            return tb.process(t);
        }

        private boolean processEmptyTag(Token t, HtmlTreeBuilder tb) {
            tb.insertEmptyElementFor(t.asStartTag());
            return true;
        }

        private boolean processMetaTag(Token t, HtmlTreeBuilder tb) {
            tb.insertEmptyElementFor(t.asStartTag());
            return true;
        }

        private boolean processTitleTag(Token t, HtmlTreeBuilder tb) {
            tb.insertElementFor(t.asStartTag());
            return true;
        }

        private boolean processRawTag(Token t, HtmlTreeBuilder tb) {
            tb.insertElementFor(t.asStartTag());
            return true;
        }

        private boolean processNoscriptTag(Token t, HtmlTreeBuilder tb) {
            tb.startNoscript(t.asStartTag());
            return true;
        }

        private boolean processScriptTag(Token t, HtmlTreeBuilder tb) {
            tb.tokeniser.transition(TokeniserState.ScriptData);
            return true;
        }

        private boolean processTemplateTag(Token t, HtmlTreeBuilder tb) {
            tb.insertElementFor(t.asStartTag());
            tb.transition(InTemplate);
            tb.pushTemplateMode(InTemplate);
            return true;
        }

        private boolean processHeadEndTag(Token t, HtmlTreeBuilder tb) {
            tb.pop();
            tb.transition(AfterHead);
            return true;
        }

        private boolean processTemplateEndTag(Token t, HtmlTreeBuilder tb) {
            tb.process(t, InHead);
            return true;
        }
    },
    // ...
}

enum HtmlTreeBuilderState {
    // ...

    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            if (isWhitespace(t)) {
                tb.insertCharacterNode(t.asCharacter());
                return true;
            } else {
                if (t.isComment()) {
                    tb.insertCommentNode(t.asComment());
                    return true;
                } else if (t.isDoctype()) {
                    tb.error(this);
                    return false;
                } else if (t.isStartTag()) {
                    return processStartTag(t, tb);
                } else if (t.isEndTag()) {
                    return processEndTag(t, tb);
                } else {
                    tb.error(this);
                    return false;
                }
            }
        }

        private boolean processStartTag(Token t, HtmlTreeBuilder tb) {
            if (t.asStartTag().normalName().equals("html")) {
                return tb.process(t, InBody);
            } else if (t.asStartTag().normalName().equals("body")) {
                tb.insertElementFor(t.asStartTag());
                tb.framesetOk(false);
                return tb.process(t, InBody);
            } else if (t.asStartTag().normalName().equals("frameset")) {
                tb.insertElementFor(t.asStartTag());
                return tb.process(t, InFrameset);
            } else if (inSorted(t.asStartTag().normalName(), InBodyStartToHead)) {
                tb.error(this);
                Element head = tb.getHeadElement();
                tb.push(head);
                return tb.process(t, InHead);
            } else {
                tb.error(this);
                return false;
            }
        }

        private boolean processEndTag(Token t, HtmlTreeBuilder tb) {
            if (inSorted(t.asEndTag().normalName(), AfterHeadBody)) {
                tb.processStartTag("body");
                return tb.process(t);
            } else {
                tb.error(this);
                return false;
            }
        }
    },
    // ...
}

enum HtmlTreeBuilderState {
    // ...

    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            switch (t.type) {
                case Character:
                    return processCharacter(t, tb);
                case Comment:
                    return processComment(t, tb);
                case Doctype:
                    return processDoctype(t, tb);
                case StartTag:
                    return inBodyStartTag(t, tb);
                case EndTag:
                    return inBodyEndTag(t, tb);
                case EOF:
                    return processEOF(t, tb);
                default:
                    tb.error(this);
                    return false;
            }
        }

        private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
            final Token.StartTag startTag = t.asStartTag();
            final String name = start