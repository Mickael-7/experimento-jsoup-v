public class HtmlTreeBuilder {
    // ... existing code

    public boolean process(Token t, HtmlTreeBuilderState state) {
        return state.process(t, this);
    }

    // ... existing code
}

public enum HtmlTreeBuilderState {
    // ... existing code

    public abstract boolean process(Token t, HtmlTreeBuilder tb);
}

public class Token {
    // ... existing code

    public static final String NULL_STRING = String.valueOf('\u0000');
}

public class HtmlTreeBuilderState {
    public static void mergeAttributes(Token.StartTag source, Element dest) {
        if (!source.hasAttributes()) return;
        Attributes destAttrs = dest.attributes();
        source.finaliseAttributeRanges(source.treeBuilder.settings);
        for (Attribute attr : source.attributes) { // only iterates public attributes
            if (destAttrs.size() >= Token.Tag.MaxAttributes) break; // repeated html and body tags share the same limit as a single start tag
            if (!destAttrs.hasKey(attr.getKey())) {
                Range.AttributeRange range = attr.sourceRange(); // grab before its parent changes
                destAttrs.put(attr);
                NodeInternals.attributeRange(destAttrs, attr.getKey(), range);
            }
        }
    }

    public static boolean isWhitespace(Token t) {
        if (t.isCharacter()) {
            String data = t.asCharacter().getData();
            return StringUtil.isBlank(data);
        }
        return false;
    }

    public static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        String data = character.getData();
        if (StringUtil.isBlank(data)) {
            tb.insertCharacterNode(character); // keep the token and its source range; no filtering needed
            return;
        }

        tb.error(state);
        String whitespace = data.replaceAll("[^\\t\\n\\f\\r ]", ""); // ignore text, but keep whitespace in the same token
        if (!whitespace.isEmpty()) {
            character.data(whitespace); // reuse the token to keep its source range
            tb.insertCharacterNode(character);
        }
    }

    public static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
        if (state != null)
            tb.tokeniser.transition(state);
        tb.markInsertionMode();
        tb.transition(Text);
        tb.insertElementFor(startTag);
    }

    public static boolean processAsHtml(Token t, HtmlTreeBuilder tb) {
        return tb.state().process(t, tb);
    }

    public static boolean breakoutToHtml(Token t, HtmlTreeBuilder tb) {
        while (!tb.getStack().isEmpty()) {
            Element current = tb.currentElement();
            if (isHtmlEl(current)
                    || HtmlTreeBuilder.isMathmlTextIntegration(current)
                    || HtmlTreeBuilder.isHtmlIntegration(current))
                break;
            tb.pop();
        }
        return processAsHtml(t, tb);
    }
}