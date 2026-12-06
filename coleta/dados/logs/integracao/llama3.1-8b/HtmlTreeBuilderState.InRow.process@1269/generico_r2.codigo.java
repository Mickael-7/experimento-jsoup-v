enum HtmlTreeBuilderState {
    // ...

    Initial {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, Initial::transition);
        }
    },
    BeforeHtml {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, BeforeHtml::transition);
        }
    },
    BeforeHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, BeforeHead::transition);
        }
    },
    InHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InHead::transition);
        }
    },
    AfterHead {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, AfterHead::transition);
        }
    },
    InBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InBody::transition);
        }
    },
    Text {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, Text::transition);
        }
    },
    InTable {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InTable::transition);
        }
    },
    InTableText {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InTableText::transition);
        }
    },
    InCaption {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InCaption::transition);
        }
    },
    InColumnGroup {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InColumnGroup::transition);
        }
    },
    InTableBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InTableBody::transition);
        }
    },
    InRow {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InRow::transition);
        }
    },
    InCell {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InCell::transition);
        }
    },
    InTemplate {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InTemplate::transition);
        }
    },
    AfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, AfterBody::transition);
        }
    },
    InFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, InFrameset::transition);
        }
    },
    AfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, AfterFrameset::transition);
        }
    },
    AfterAfterBody {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, AfterAfterBody::transition);
        }
    },
    AfterAfterFrameset {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, AfterAfterFrameset::transition);
        }
    },
    ForeignContent {
        @Override boolean process(Token t, HtmlTreeBuilder tb) {
            return processToken(t, tb, ForeignContent::transition);
        }
    };

    private static boolean processToken(Token t, HtmlTreeBuilder tb, Transition transition) {
        return processToken(t, tb, transition, false);
    }

    private static boolean processToken(Token t, HtmlTreeBuilder tb, Transition transition, boolean reprocess) {
        switch (t.type) {
            case Character:
                if (t.isWhitespace()) {
                    tb.insertCharacterNode(t.asCharacter());
                } else {
                    tb.error(this);
                    tb.insertCharacterNode(t.asCharacter());
                }
                break;
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                break;
            case StartTag:
                processStartTag(t, tb);
                break;
            case EndTag:
                processEndTag(t, tb);
                break;
            case EOF:
                tb.error(this);
                break;
            default:
                Validate.wtf("Unexpected state: " + t.type);
        }
        return transition.process(t, tb, reprocess);
    }

    private static void processStartTag(Token t, HtmlTreeBuilder tb) {
        Token.StartTag startTag = t.asStartTag();
        String name = startTag.normalName();

        switch (name) {
            case "html":
                tb.insertElementFor(startTag);
                break;
            case "body":
                tb.insertElementFor(startTag);
                tb.framesetOk(false);
                break;
            case "frameset":
                tb.insertElementFor(startTag);
                tb.transition(InFrameset);
                break;
            case "head":
                tb.insertElementFor(startTag);
                tb.setHeadElement(tb.insertElementFor(startTag));
                tb.transition(InHead);
                break;
            case "template":
                tb.insertElementFor(startTag);
                tb.transition(InTemplate);
                tb.pushTemplateMode(InTemplate);
                break;
            default:
                if (inSorted(name, Constants.InBodyStartToHead)) {
                    tb.error(this);
                    tb.processStartTag("html");
                    tb.transition(BeforeHead);
                    return;
                }
                Tag tag = tb.tagFor(startTag);
                TokeniserState textState = tag.textState();
                if (textState != null) {
                    HandleTextState(startTag, tb, textState);
                } else if (inSorted(name, Constants.InBodyStartPClosers)) {
                    tb.insertElementFor(startTag);
                } else if (inSorted(name, Constants.InBodyStartApplets)) {
                    tb.insertElementFor(startTag);
                    tb.insertMarkerToFormattingElements();
                    tb.framesetOk(false);
                } else if (inSorted(name, Constants.InBodyStartMedia)) {
                    tb.insertEmptyElementFor(startTag);
                } else {
                    tb.insertElementFor(startTag);
                }
        }
    }

    private static void processEndTag(Token t, HtmlTreeBuilder tb) {
        Token.EndTag endTag = t.asEndTag();
        String name = endTag.normalName();

        switch (name) {
            case "head":
                tb.pop();
                tb.transition(AfterHead);
                break;
            case "body":
                tb.pop();
                tb.transition(AfterBody);
                break;
            case "html":
                tb.pop();
                tb.transition(AfterAfterBody);
                break;
            case "frameset":
                tb.pop();
                tb.transition(AfterFrameset);
                break;
            case "template":
                tb.error(this);
                tb.pop();
                tb.transition(InHead);
                break;
            case "table":
                tb.popStackToClose("table");
                tb.transition(InTable);
                break;
            case "tr":
                tb.popStackToClose("tr");
                tb.transition(InTableBody);
                break;
            case "td":
                tb.generateImpliedEndTags();
                if (!tb.currentElementIs("td"))
                    tb.error(this);
                tb.popStackToClose("td");
                tb.transition(InRow);
                break;
            case "th":
                tb.generateImpliedEndTags();
                if (!tb.currentElementIs("th"))
                    tb.error(this);
                tb.popStackToClose("th");
                tb.transition(InRow);
                break;
            case "tbody":
                tb.popStackToClose("tbody");
                tb.transition(InTableBody);
                break;
            case "tfoot":
                tb.popStackToClose("tfoot");
                tb.transition(InTableBody);
                break;
            case "thead":
                tb.popStackToClose("thead");
                tb.transition(InTableBody);
                break;
            default:
                if (inSorted(name, Constants.InCellNames)) {
                    tb.generateImpliedEndTags();
                    if (!tb.currentElementIs(name))
                        tb.error(this);
                    tb.popStackToClose(name);
                    tb.clearFormattingElementsToLastMarker();
                    tb.transition(InRow);
                } else if (inSorted(name, Constants.InCellCol)) {
                    tb.error(this);
                    tb.pop();
                    tb.transition(InCell);
                } else if (inSorted(name, Constants.InCellBody)) {
                    tb.error(this);
                    tb.pop();
                    tb.transition(InTableBody);
                } else if (inSorted(name, Constants.InCellTable)) {
                    tb.error(this);
                    tb.pop();
                    tb.transition(InTable);
                } else {
                    tb.error(this);
                }
        }
    }

    private static void HandleTextState(Token.StartTag startTag, HtmlTreeBuilder tb, @Nullable TokeniserState state) {
        if (state != null)
            tb.tokeniser.transition(state);
        tb.markInsertionMode();
        tb.transition(Text);
        tb.insertElementFor(startTag);
    }

    private interface Transition {
        boolean process(Token t, HtmlTreeBuilder tb, boolean reprocess);
    }

    private static final String nullString = String.valueOf('\u0000');

    private static boolean isWhitespace(Token t) {
        if (t.isCharacter()) {
            String data = t.asCharacter().getData();
            return StringUtil.isBlank(data);
        }
        return false;
    }

    private static void processFramesetCharacters(Token.Character character, HtmlTreeBuilder tb, HtmlTreeBuilderState state) {
        String data = character.getData();
        if (StringUtil.isBlank(data)) {
            tb.insertCharacterNode(character); // keep the token and its