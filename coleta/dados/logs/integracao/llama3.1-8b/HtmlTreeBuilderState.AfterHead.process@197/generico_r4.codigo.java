public enum HtmlTreeBuilderState {
    // ... (all states remain the same)

    AfterHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterHead(t, tb);
        }
    },

    // ... (all other states remain the same)

    private boolean processAfterHead(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter());
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isDoctype()) {
            tb.error(this);
            return false;
        } else if (t.isStartTag()) {
            Token.StartTag startTag = t.asStartTag();
            String name = startTag.normalName();
            if (name.equals("html")) {
                return tb.process(t, InBody);
            } else if (name.equals("body")) {
                tb.insertElementFor(startTag);
                tb.framesetOk(false);
                tb.transition(InBody);
            } else if (name.equals("frameset")) {
                tb.insertElementFor(startTag);
                tb.transition(InFrameset);
            } else if (inSorted(name, InBodyStartToHead)) {
                tb.error(this);
                Element head = tb.getHeadElement();
                tb.push(head);
                tb.process(t, InHead);
                tb.removeFromStack(head);
            } else if (name.equals("head")) {
                tb.error(this);
                return false;
            } else {
                return anythingElse(t, tb);
            }
        } else if (t.isEndTag()) {
            String name = t.asEndTag().normalName;
            if (inSorted(name, AfterHeadBody)) {
                anythingElse(t, tb);
            } else if (name.equals("template")) {
                tb.process(t, InHead);
            }
            else {
                tb.error(this);
                return false;
            }
        } else {
            anythingElse(t, tb);
        }
        return true;
    },

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        tb.processStartTag("body");
        tb.framesetOk(true);
        return tb.process(t);
    }
}

public class HtmlTreeBuilder {
    // ... (rest of the class remains the same)

    private boolean process(Token t) {
        return state.process(t, this);
    }

    private void error(HtmlTreeBuilderState state) {
        // ... (error handling implementation remains the same)
    }
}