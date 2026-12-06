enum HtmlTreeBuilderState {
    // ...

    /**
     * Process a token in the tree builder.
     *
     * @param token    the token to process
     * @param tb       the tree builder
     * @return true if the token was processed, false otherwise
     */
    InTable {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, this);
        }
    },
    // ...

    private static boolean processToken(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        if (t.isCharacter() && tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), InTableFoster)) {
            tb.resetPendingTableCharacters();
            tb.markInsertionMode();
            tb.transition(InTableText);
            return tb.process(t);
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
            return true;
        } else if (t.isDoctype()) {
            tb.error(this);
            return false;
        } else if (t.isStartTag()) {
            Token.StartTag startTag = t.asStartTag();
            String name = startTag.normalName();
            if (name.equals("caption")) {
                tb.clearStackToTableContext();
                tb.insertMarkerToFormattingElements();
                tb.insertElementFor(startTag);
                tb.transition(InCaption);
            } else if (name.equals("colgroup")) {
                tb.clearStackToTableContext();
                tb.insertElementFor(startTag);
                tb.transition(InColumnGroup);
            } else if (name.equals("col")) {
                tb.clearStackToTableContext();
                tb.processStartTag("colgroup");
                return tb.process(t);
            } else if (inSorted(name, InTableToBody)) {
                tb.clearStackToTableContext();
                tb.insertElementFor(startTag);
                tb.transition(InTableBody);
            } else if (inSorted(name, InTableAddBody)) {
                tb.clearStackToTableContext();
                tb.processStartTag("tbody");
                return tb.process(t);
            } else if (name.equals("table")) {
                tb.error(this);
                if (!tb.inTableScope(name)) { // ignore it
                    return false;
                } else {
                    tb.popStackToClose(name);
                    if (!tb.resetInsertionMode()) {
                        // not per spec - but haven't transitioned out of table. so try something else
                        tb.insertElementFor(startTag);
                        return true;
                    }
                    return tb.process(t);
                }
            } else if (inSorted(name, InTableToHead)) {
                return tb.process(t, InHead);
            } else if (name.equals("noscript")) {
                tb.startNoscript(startTag);
            } else if (name.equals("input")) {
                if (!(startTag.hasAttributes() && equalsIgnoreAsciiCase(startTag.attributes.get("type"), "hidden"))) {
                    return anythingElse(t, tb);
                } else {
                    tb.insertEmptyElementFor(startTag);
                }
            } else if (name.equals("form")) {
                tb.error(this);
                if (tb.getFormElement() != null && !tb.isParsingTemplateContents())
                    return false;
                tb.insertFormElement(startTag, false);
            } else {
                return anythingElse(t, tb);
            }
            return true;
        } else if (t.isEndTag()) {
            Token.EndTag endTag = t.asEndTag();
            String name = endTag.normalName();

            if (name.equals("table")) {
                if (!tb.inTableScope(name)) {
                    tb.error(this);
                    return false;
                } else {
                    tb.popStackToClose("table");
                    tb.resetInsertionMode();
                }
            } else if (inSorted(name, InTableEndErr)) {
                tb.error(this);
                return false;
            } else if (name.equals("template")) {
                tb.process(t, InHead);
            } else {
                return anythingElse(t, tb);
            }
            return true;
        } else if (t.isEOF()) {
            return tb.process(t, InBody);
        }
        return anythingElse(t, tb);
    }

    private static boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        tb.processWithFosterInserts(t);
        return true;
    }
}

// ...

private static boolean process(Token t, HtmlTreeBuilder tb) {
    return processToken(t, tb, state());
}

private static boolean processToken(Token t, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
    // ...
}

private static boolean anythingElse(Token t, HtmlTreeBuilder tb) {
    // ...
}