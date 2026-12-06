enum HtmlTreeBuilderState {
    // ...

    InColumnGroup {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processTokens(t, tb, new InColumnGroupState());
        }
    };

    private interface State {
        boolean process(Token t, HtmlTreeBuilder tb);
    }

    private static boolean processTokens(Token t, HtmlTreeBuilder tb, State state) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter());
            return true;
        }

        switch (t.type) {
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                break;
            case StartTag:
                Token.StartTag startTag = t.asStartTag();
                switch (startTag.normalName()) {
                    case "html":
                        return tb.process(t, InBody);
                    case "col":
                        tb.insertEmptyElementFor(startTag);
                        break;
                    case "template":
                        tb.process(t, InHead);
                        break;
                    default:
                        return state.process(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag endTag = t.asEndTag();
                String name = endTag.normalName();
                switch (name) {
                    case "colgroup":
                        if (!tb.currentElementIs(name)) {
                            tb.error(this);
                            return false;
                        } else {
                            tb.pop();
                            tb.transition(InTable);
                        }
                        break;
                    case "col":
                        tb.error(this);
                        return false;
                    case "template":
                        tb.process(t, InHead);
                        break;
                    default:
                        return state.process(t, tb);
                }
                break;
            case EOF:
                return tb.process(t, InBody);
            default:
                return state.process(t, tb);
        }
        return true;
    }

    static class InColumnGroupState implements State {
        @Override
        public boolean process(Token t, HtmlTreeBuilder tb) {
            return anythingElse(t, tb);
        }

        private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
            if (!tb.currentElementIs("colgroup")) {
                tb.error(this);
                return false;
            }
            tb.pop();
            tb.transition(InTable);
            tb.process(t);
            return true;
        }
    }
}