public enum HtmlTreeBuilderState {
    // ...

    /**
     * Processes the given token in the current state.
     * 
     * @param t the token to process
     * @param tb the HTML tree builder
     * @return true if the token is successfully processed, false otherwise
     */
    public boolean process(Token t, HtmlTreeBuilder tb) {
        return processImpl(t, tb);
    }

    private boolean processImpl(Token t, HtmlTreeBuilder tb) {
        switch (this) {
            case Initial:
                return initialProcess(t, tb);
            case BeforeHtml:
                return beforeHtmlProcess(t, tb);
            case BeforeHead:
                return beforeHeadProcess(t, tb);
            case InHead:
                return inHeadProcess(t, tb);
            case AfterHead:
                return afterHeadProcess(t, tb);
            case InBody:
                return inBodyProcess(t, tb);
            case Text:
                return textProcess(t, tb);
            case InTable:
                return inTableProcess(t, tb);
            case InTableText:
                return inTableTextProcess(t, tb);
            case InCaption:
                return inCaptionProcess(t, tb);
            case InColumnGroup:
                return inColumnGroupProcess(t, tb);
            case InTableBody:
                return inTableBodyProcess(t, tb);
            case InRow:
                return inRowProcess(t, tb);
            case InCell:
                return inCellProcess(t, tb);
            case InTemplate:
                return inTemplateProcess(t, tb);
            case AfterBody:
                return afterBodyProcess(t, tb);
            case InFrameset:
                return inFramesetProcess(t, tb);
            case AfterFrameset:
                return afterFramesetProcess(t, tb);
            case AfterAfterBody:
                return afterAfterBodyProcess(t, tb);
            case AfterAfterFrameset:
                return afterAfterFramesetProcess(t, tb);
            case ForeignContent:
                return foreignContentProcess(t, tb);
            default:
                throw new AssertionError("Unknown state: " + this);
        }
    }

    // ...

    private boolean initialProcess(Token t, HtmlTreeBuilder tb) {
        if (isWhitespace(t)) {
            return true; // ignore whitespace until we get the first content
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

    private boolean inBodyProcess(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                Token.Character c = t.asCharacter();
                c.normalizeNulls(false);
                if (!c.getData().isEmpty()) tb.addPendingTableCharacters(c);
                break;
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                // if current node is script: already started
                tb.pop();
                tb.transition(tb.originalState());
                if (tb.state() == Text) // stack is such that we couldn't transition out; just close
                    tb.transition(InBody);
                return tb.process(t);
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

    private boolean inTemplateProcess(Token t, HtmlTreeBuilder tb) {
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
                name = t.asEndTag().normalName();
                if (name.equals("template"))
                    tb.process(t, InHead);
                else {
                    tb.error(this);
                    return false;
                }
                break;
            case EOF:
                if (!tb.onStack("template")) { // stop parsing
                    return true;
                }
                while (tb.onStack("template")) {
                    tb.error(this);
                    tb.popStackToClose("template");
                    tb.clearFormattingElementsToLastMarker();
                    tb.popTemplateMode();
                    tb.resetInsertionMode();
                }
                return tb.process(t);
            default:
                Validate.wtf("Unexpected state: " + t.type); // XmlDecl only in XmlTreeBuilder
        }
        return true;
    }

    // ...

    private boolean foreignContentProcess(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                Token.Character c = t.asCharacter();
                // nulls produce replacement text but do not disable a later frameset
                boolean disableFrameset = tb.framesetOk() && !StringUtil.isBlank(
                    c.hasNull ? c.getData().replace(nullString, "") : c.getData());
                tb.insertCharacterNode(c, true);
                if (disableFrameset) tb.framesetOk(false);
                break;
            case Comment:
                tb.insertCommentNode(t.asComment());
                break;
            case Doctype:
                tb.error(this);
                break;
            case StartTag:
                Token.StartTag start = t.asStartTag();
                if (StringUtil.in(start.normalName, InForeignToHtml))
                    return breakoutToHtml(t, tb);
                if (start.normalName.equals("font") && (
                    start.hasAttributeIgnoreCase("color")
                        || start.hasAttributeIgnoreCase("face")
                        || start.hasAttributeIgnoreCase("size")))
                    return breakoutToHtml(t, tb);

                // Any other start:
                String namespace = tb.currentElNs();
                tb.insertForeignElementFor(start, namespace);
                // (self-closing handled in insert)
                // if self-closing svg script -- level and execution elided

                // seemingly not in spec, but as browser behavior, get into ScriptData state for svg script; and allow custom data tags
                TokeniserState textState = tb.tagFor(start.tagName.value(), start.normalName, namespace, tb.settings).textState();
                if (textState != null) {
                    if (start.normalName.equals("script"))
                        tb.tokeniser.transition(TokeniserState.ScriptData);
                    else
                        tb.tokeniser.transition(textState);
                }

                break;

            case EndTag:
                Token.EndTag end = t.asEndTag();
                if (end.normalName.equals("br") || end.normalName.equals("p"))
                    return breakoutToHtml(t, tb);
                if (end.normalName.equals("script") && tb.currentElementIs("script", Parser.NamespaceSvg)) {
                    // script level and execution elided.
                    tb.pop();
                    return true;
                }

                // Any other end tag
                ArrayList<Element> stack = tb.getStack();
                if (stack.isEmpty())
                    Validate.wtf("Stack unexpectedly empty");
                int i = stack.size() - 1;
                Element el = stack.get(i);
                if (!el.nameIs(end.normalName))
                    tb.error(this);
                while (i != 0) {
                    if (el.nameIs(end.normalName)) {
                        tb.popStackToCloseAnyNamespace(el.normalName());
                        return true;
                    }
                    i--;
                    el = stack.get(i);
                    if (isHtmlEl(el)) {
                        return processAsHtml(t, tb);
                    }
                }
                break;