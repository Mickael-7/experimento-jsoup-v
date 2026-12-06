public enum HtmlTreeBuilderState {
    // ...

    public boolean process(Token t, HtmlTreeBuilder tb) {
        return processState(t, tb);
    }

    private boolean processState(Token t, HtmlTreeBuilder tb) {
        switch (this) {
            case Initial:
                return processInitial(t, tb);
            case BeforeHtml:
                return processBeforeHtml(t, tb);
            case BeforeHead:
                return processBeforeHead(t, tb);
            case InHead:
                return processInHead(t, tb);
            case AfterHead:
                return processAfterHead(t, tb);
            case InBody:
                return processInBody(t, tb);
            case Text:
                return processText(t, tb);
            case InTable:
                return processInTable(t, tb);
            case InTableText:
                return processInTableText(t, tb);
            case InCaption:
                return processInCaption(t, tb);
            case InColumnGroup:
                return processInColumnGroup(t, tb);
            case InTableBody:
                return processInTableBody(t, tb);
            case InRow:
                return processInRow(t, tb);
            case InCell:
                return processInCell(t, tb);
            case InTemplate:
                return processInTemplate(t, tb);
            case AfterBody:
                return processAfterBody(t, tb);
            case InFrameset:
                return processInFrameset(t, tb);
            case AfterFrameset:
                return processAfterFrameset(t, tb);
            case AfterAfterBody:
                return processAfterAfterBody(t, tb);
            case AfterAfterFrameset:
                return processAfterAfterFrameset(t, tb);
            case ForeignContent:
                return processForeignContent(t, tb);
            default:
                Validate.wtf("Unexpected state: " + this);
                return false;
        }
    }

    // ...

    private boolean processInitial(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            return true;
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (t.isDoctype()) {
            // todo: parse error check on expected doctypes
            Token.Doctype d = t.asDoctype();
            String name = tb.settings.preserveTagCase() ? d.getName() : asciiLowerCase(d.getName());
            DocumentType doctype = new DocumentType(name, d.getPublicIdentifier(), d.getSystemIdentifier());
            doctype.setPubSysKey(d.getPubSysKey());
            tb.getDocument().appendChild(doctype);
            tb.onNodeInserted(doctype);
            // todo: quirk state check on more doctype ids, if deemed useful (most are ancient legacy and presumably irrelevant)
            if (d.isForceQuirks() || !doctype.name().equals("html") || equalsIgnoreAsciiCase(doctype.publicId(), "HTML"))
                tb.getDocument().quirksMode(Document.QuirksMode.quirks);
            tb.transition(BeforeHtml);
        } else {
            // todo: check not iframe srcdoc
            tb.getDocument().quirksMode(Document.QuirksMode.quirks); // missing doctype
            tb.transition(BeforeHtml);
            return tb.process(t); // re-process token
        }
        return true;
    }

    // ...

    private boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
        if (t.isDoctype()) {
            tb.error(this);
            return false;
        } else if (t.isComment()) {
            tb.insertCommentNode(t.asComment());
        } else if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
        } else if (t.isStartTag() && t.asStartTag().normalName().equals("html")) {
            tb.insertElementFor(t.asStartTag());
            tb.transition(BeforeHead);
        } else if (t.isEndTag() && (inSorted(t.asEndTag().normalName(), BeforeHtmlToHead))) {
            return anythingElse(t, tb);
        } else if (t.isEndTag()) {
            tb.error(this);
            return false;
        } else {
            return anythingElse(t, tb);
        }
        return true;
    }

    // ...

    private boolean processInHead(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            tb.insertCharacterNode(t.asCharacter()); // out of spec - include whitespace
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
                Token.StartTag start = t.asStartTag();
                name = start.normalName();
                if (name.equals("html")) {
                    return InBody.process(t, tb);
                } else if (inSorted(name, InHeadEmpty)) {
                    Element el = tb.insertEmptyElementFor(start);
                    // jsoup special: update base the first time it is seen
                    if (name.equals("base") && el.hasAttr("href"))
                        tb.maybeSetBaseUri(el);
                } else if (name.equals("meta")) {
                    tb.insertEmptyElementFor(start);
                } else if (name.equals("title")) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (inSorted(name, InHeadRaw)) {
                    HandleTextState(start, tb, tb.tagFor(start).textState());
                } else if (name.equals("noscript")) {
                    tb.startNoscript(start);
                } else if (name.equals("script")) {
                    // skips some script rules as won't execute them
                    HandleTextState(start, tb, TokeniserState.ScriptData);
                } else if (name.equals("head")) {
                    tb.error(this);
                    return false;
                } else if (name.equals("template")) {
                    tb.insertElementFor(start);
                    tb.insertMarkerToFormattingElements();
                    tb.framesetOk(false);
                    tb.transition(InTemplate);
                    tb.pushTemplateMode(InTemplate);
                } else {
                    return anythingElse(t, tb);
                }
                break;
            case EndTag:
                Token.EndTag end = t.asEndTag();
                name = end.normalName();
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

    // ...

    private boolean processInBody(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character: {
                Token.Character c = t.asCharacter();
                c.normalizeNulls(false);
                if (c.getData().isEmpty()) break;
                boolean disableFrameset = tb.framesetOk() && !isWhitespace(c);
                tb.reconstructFormattingElements();
                tb.insertCharacterNode(c);
                if (disableFrameset) tb.framesetOk(false);
                break;
            }
            case Comment: {
                tb.insertCommentNode(t.asComment());
                break;
            }
            case Doctype: {
                tb.error(this);
                return false;
            }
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

    // ...

    private boolean processInTemplate(Token t, HtmlTreeBuilder tb) {
        final String name;
        switch (t.type) {
            case Character:
            case Comment:
            case Doctype:
                tb.process(t, InBody);
                break;
            case StartTag:
                name = t.asStartTag().normalName();
                if (inSorted(name, InTemplateToHead))
                    tb.process(t, InHead);
                else if (inSorted(name, InTemplateToTable)) {
                    tb.popTemplateMode();
                    tb.pushTemplateMode(InTable);
                    tb.transition(InTable);
                    return tb.process(t);
                }
                else if (name.equals("col")) {
                    tb.popTemplateMode();
                    tb.pushTemplateMode(InColumnGroup);
                    tb.transition(InColumnGroup);
                    return tb.process(t);
                } else if (name.equals("tr")) {
                    tb.popTemplateMode();
                    tb.pushTemplateMode(InTableBody);
                    tb.transition(InTableBody);
                    return tb.process(t);
                } else if (name.equals("td") || name.equals("th")) {
                    tb.popTemplateMode();
                    tb.pushTemplateMode(InRow);
                    tb.transition(InRow);
                    return tb.process(t);
                } else {
                    tb.popTemplateMode();
                    tb.pushTemplateMode(InBody);
                    tb.transition(InBody);
                    return tb.process(t);
                }

                break;
            case EndTag: