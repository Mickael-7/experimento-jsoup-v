public enum HtmlTreeBuilderState {
    // existing states...

    InHead {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInHead(t, tb);
        }
    },
    InBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInBody(t, tb);
        }
    },
    InTable {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTable(t, tb);
        }
    },
    InCaption {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInCaption(t, tb);
        }
    },
    InColumnGroup {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInColumnGroup(t, tb);
        }
    },
    InTableBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTableBody(t, tb);
        }
    },
    InRow {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInRow(t, tb);
        }
    },
    InCell {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInCell(t, tb);
        }
    },
    InTemplate {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInTemplate(t, tb);
        }
    },
    AfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterBody(t, tb);
        }
    },
    InFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processInFrameset(t, tb);
        }
    },
    AfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterFrameset(t, tb);
        }
    },
    AfterAfterBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterAfterBody(t, tb);
        }
    },
    AfterAfterFrameset {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processAfterAfterFrameset(t, tb);
        }
    },
    ForeignContent {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processForeignContent(t, tb);
        }
    };

    private static boolean processInHead(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
            return true;
        }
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
                // rest of the code...
        }
        return true;
    }

    private static boolean processInBody(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character: {
                Token.Character c = t.asCharacter();
                c.normalizeNulls(false);
                if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
                break;
            }
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                break;
            case StartTag:
                return inBodyStartTag(t, tb);
            case EndTag:
                return inBodyEndTag(t, tb);
            case EOF:
                if (tb.templateModeSize() > 0)
                    return tb.process(t, InTemplate);
                if (tb.onStackNot(InBodyEndOtherErrors))
                    tb.error(this);
                // stop parsing
                break;
            default:
                Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
        }
        return true;
    }

    private static boolean processInTable(Token t, HtmlTreeBuilder tb) {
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

    private static boolean processInCaption(Token t, HtmlTreeBuilder tb) {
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
                        return anythingElse(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag endTag = t.asEndTag();
                String name = endTag.normalName();
                switch (name) {
                    case "caption":
                        if (!tb.inTableScope("caption")) { // fragment case
                            tb.error(this);
                            return false;
                        } else {
                            tb.generateImpliedEndTags();
                            if (!tb.currentElementIs("caption")) tb.error(this);
                            tb.popStackToClose("caption");
                            tb.clearFormattingElementsToLastMarker();
                            tb.transition(InTable);
                        }
                        break;
                    case "table":
                        if (!tb.inTableScope("caption")) { // fragment case
                            tb.error(this);
                            return false;
                        }
                        tb.generateImpliedEndTags(false);
                        if (!tb.currentElementIs("caption")) tb.error(this);
                        tb.popStackToClose("caption");
                        tb.clearFormattingElementsToLastMarker();
                        tb.transition(InTable);
                        InTable.process(t, tb); // doesn't check foreign context
                        break;
                    case "template":
                        tb.process(t, InHead);
                        break;
                    default:
                        return anythingElse(t, tb);
                }
                return true;
            case EOF:
                return tb.process(t, InBody);
            default:
                return anythingElse(t, tb);
        }
        return true;
    }

    private static boolean processInColumnGroup(Token t, HtmlTreeBuilder