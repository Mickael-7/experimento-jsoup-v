enum HtmlTreeBuilderState {
    // ...

    InTable {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb);
        }
    },

    InTableText {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processTextToken(t, tb);
        }
    },

    InCaption {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processCaptionToken(t, tb);
        }
    },

    InColumnGroup {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processColumnGroupToken(t, tb);
        }
    },

    InTableBody {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processTableBodyToken(t, tb);
        }
    },

    InRow {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processRowToken(t, tb);
        }
    },

    InCell {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processCellToken(t, tb);
        }
    },

    InTemplate {
        @Override
        boolean process(Token t, HtmlTreeBuilder tb) {
            return processTemplateToken(t, tb);
        }
    },

    // ...

    private boolean processToken(Token t, HtmlTreeBuilder tb) {
        // Extract the token type and data from the token
        Token.TokenType type = t.type;
        String data = t.getData();

        switch (type) {
            case Character:
                if (tb.hasCurrentElement() && inSorted(tb.currentElement().normalName(), InTableFoster)) {
                    tb.resetPendingTableCharacters();
                    tb.markInsertionMode();
                    tb.transition(InTableText);
                    return tb.process(t);
                } else {
                    tb.insertCharacterNode(t.asCharacter());
                    break;
                }
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                return false;
            case StartTag:
                Token.StartTag startTag = t.asStartTag();
                String name = startTag.normalName();
                // Handle different types of start tags
                switch (name) {
                    case "caption":
                        tb.clearStackToTableContext();
                        tb.insertMarkerToFormattingElements();
                        tb.insertElementFor(startTag);
                        tb.transition(InCaption);
                        break;
                    case "colgroup":
                        tb.clearStackToTableContext();
                        tb.insertElementFor(startTag);
                        tb.transition(InColumnGroup);
                        break;
                    case "col":
                        tb.clearStackToTableContext();
                        tb.processStartTag("colgroup");
                        return tb.process(t);
                    case "tr":
                        tb.clearStackToTableBodyContext();
                        tb.insertElementFor(startTag);
                        tb.transition(InRow);
                        break;
                    case "table":
                        tb.error(this);
                        if (!tb.inTableScope(name)) { // ignore it
                            return false;
                        } else {
                            tb.popStackToClose(name);
                            if (!tb.resetInsertionMode()) {
                                tb.insertElementFor(startTag);
                                return true;
                            }
                            return tb.process(t);
                        }
                    case "tbody":
                        tb.clearStackToTableBodyContext();
                        tb.insertElementFor(startTag);
                        tb.transition(InTableBody);
                        break;
                    case "tfoot":
                        tb.clearStackToTableBodyContext();
                        tb.insertElementFor(startTag);
                        tb.transition(InTableBody);
                        break;
                    case "thead":
                        tb.clearStackToTableBodyContext();
                        tb.insertElementFor(startTag);
                        tb.transition(InTableBody);
                        break;
                    case "td":
                    case "th":
                        tb.clearStackToTableRowContext();
                        tb.insertElementFor(startTag);
                        tb.transition(InCell);
                        tb.insertMarkerToFormattingElements();
                        break;
                    case "form":
                        tb.error(this);
                        if (tb.getFormElement() != null && !tb.isParsingTemplateContents())
                            return false;
                        tb.insertFormElement(startTag, false);
                        break;
                    case "plaintext":
                        tb.tokeniser.ignoreLeadingLf();
                        tb.framesetOk(false);
                        HandleTextState(startTag, tb, tb.tagFor(startTag).textState());
                        break;
                    case "noscript":
                        tb.reconstructFormattingElements();
                        tb.startNoscript(startTag);
                        break;
                    default:
                        return anythingElse(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag endTag = t.asEndTag();
                name = endTag.normalName();
                // Handle different types of end tags
                switch (name) {
                    case "table":
                        if (!tb.inTableScope(name)) {
                            tb.error(this);
                            return false;
                        } else {
                            tb.popStackToClose(name);
                            tb.resetInsertionMode();
                        }
                        break;
                    case "template":
                        tb.process(t, InHead);
                        break;
                    default:
                        return anythingElse(t, tb);
                }
                break;
            case EOF:
                return tb.process(t, InBody);
            default:
                return anythingElse(t, tb);
        }
        return true;
    },

    // ...

    private boolean anythingElse(Token t, HtmlTreeBuilder tb) {
        tb.error(this);
        tb.processWithFosterInserts(t);
        return true;
    }

    private boolean processTextToken(Token t, HtmlTreeBuilder tb) {
        // Extract the token type and data from the token
        Token.TokenType type = t.type;
        String data = t.getData();

        switch (type) {
            case Character:
                Token.Character c = t.asCharacter();
                c.normalizeNulls(false);
                if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
                break;
            case EOF:
                tb.transition(tb.originalState());
                return tb.process(t);
            default:
                // Insert gathered table text into the correct element:
                if (tb.getPendingTableCharacters().size() > 0) {
                    final Token og = tb.currentToken; // update current token, so we can track cursor pos correctly
                    for (Token.Character character : tb.getPendingTableCharacters()) {
                        tb.currentToken = character;
                        if (!isWhitespace(character)) {
                            // InTable anything else section:
                            tb.error(this);
                            tb.processWithFosterInserts(character);
                        } else
                            tb.insertCharacterNode(character);
                    }
                    tb.currentToken = og;
                    tb.resetPendingTableCharacters();
                }
                tb.transition(tb.originalState());
                return tb.process(t);
        }
        return true;
    }

    private boolean processCaptionToken(Token t, HtmlTreeBuilder tb) {
        // Extract the token type and data from the token
        Token.TokenType type = t.type;
        String data = t.getData();

        switch (type) {
            case StartTag:
                Token.StartTag startTag = t.asStartTag();
                String name = startTag.normalName();
                if (name.equals("caption")) {
                    tb.clearStackToTableContext();
                    tb.insertMarkerToFormattingElements();
                    tb.insertElementFor(startTag);
                    tb.transition(InCaption);
                } else if (name.equals("table")) {
                    tb.error(this);
                    if (!tb.inTableScope(name)) { // ignore it
                        return false;
                    } else {
                        tb.popStackToClose(name);
                        if (!tb.resetInsertionMode()) {
                            tb.insertElementFor(startTag);
                            return true;
                        }
                        return tb.process(t);
                    }
                } else if (name.equals("template")) {
                    tb.process(t, InHead);
                } else {
                    return anythingElse(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag endTag = t.asEndTag();
                String endName = endTag.normalName();
                if (endName.equals("caption")) {
                    if (!tb.inTableScope(endName)) {
                        tb.error(this); // frag
                        return false;
                    }
                    tb.clearStackToTableContext();
                    tb.pop(); // tr
                    tb.transition(InTable);
                } else if (endName.equals("table")) {
                    if (!tb.inTableScope("caption")) {
                        tb.error(this);
                        return false;
                    }
                    tb.clearStackToTableContext();
                    tb.pop(); // tr
                    tb.transition(InTable);
                    return tb.process(t);
                } else if (endName.equals("template")) {
                    tb.process(t, InHead);
                } else {
                    return anythingElse(t, tb);
                }
                break;
            default:
                return anythingElse(t, tb);
        }
        return true;
    }

    private boolean processColumnGroupToken(Token t, HtmlTreeBuilder tb) {
        // Extract the token type and data from the token
        Token.TokenType type = t.type;
        String data = t.getData();

        switch (type) {
            case Character:
                tb.insertCharacterNode(t.asCharacter());
                break;
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                return false;
            case StartTag:
                Token.StartTag startTag = t.asStartTag();
                String name = startTag.normalName();
                if (name.equals("html")) {
                    return tb.process(t, InBody);
                } else if (name.equals("col")) {
                    tb.insertEmptyElementFor(startTag);
                    break;
                } else if (name.equals("template")) {
                    tb.process(t, InHead);
                    break;
                } else {
                    return anythingElse(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag endTag = t.asEndTag();
                String endName = endTag.normalName();
                if