public class HtmlTreeBuilderState {
    // ... other states ...

    enum InBodyState {
        InBodyStartTag,
        InBodyCharacter,
        InBodyComment,
        InBodyDoctype,
        InBodyEndTag,
        InBodyText
    }

    enum InTableState {
        InTableStartTag,
        InTableCharacter,
        InTableComment,
        InTableDoctype,
        InTableEndTag,
        InTableText
    }

    enum InFramesetState {
        InFramesetStartTag,
        InFramesetCharacter,
        InFramesetComment,
        InFramesetDoctype,
        InFramesetEndTag,
        InFramesetText
    }

    // ... other states ...

    private boolean process(Token t, HtmlTreeBuilder tb) {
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
            case InBodyState.InBodyStartTag:
                return inBodyStartTag(t, tb);
            case InBodyState.InBodyCharacter:
                return inBodyCharacter(t, tb);
            case InBodyState.InBodyComment:
                return inBodyComment(t, tb);
            case InBodyState.InBodyDoctype:
                return inBodyDoctype(t, tb);
            case InBodyState.InBodyEndTag:
                return inBodyEndTag(t, tb);
            case InBodyState.InBodyText:
                return inBodyText(t, tb);
            case InTable:
                return inTableProcess(t, tb);
            case InTableState.InTableStartTag:
                return inTableStartTag(t, tb);
            case InTableState.InTableCharacter:
                return inTableCharacter(t, tb);
            case InTableState.InTableComment:
                return inTableComment(t, tb);
            case InTableState.InTableDoctype:
                return inTableDoctype(t, tb);
            case InTableState.InTableEndTag:
                return inTableEndTag(t, tb);
            case InTableState.InTableText:
                return inTableText(t, tb);
            case InFrameset:
                return inFramesetProcess(t, tb);
            case InFramesetState.InFramesetStartTag:
                return inFramesetStartTag(t, tb);
            case InFramesetState.InFramesetCharacter:
                return inFramesetCharacter(t, tb);
            case InFramesetState.InFramesetComment:
                return inFramesetComment(t, tb);
            case InFramesetState.InFramesetDoctype:
                return inFramesetDoctype(t, tb);
            case InFramesetState.InFramesetEndTag:
                return inFramesetEndTag(t, tb);
            case InFramesetState.InFramesetText:
                return inFramesetText(t, tb);
            case ForeignContent:
                return foreignContentProcess(t, tb);
            default:
                throw new UnsupportedOperationException();
        }
    }

    private boolean initialProcess(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean beforeHtmlProcess(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean beforeHeadProcess(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inHeadProcess(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean afterHeadProcess(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inBodyProcess(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                return inBodyCharacter(t, tb);
            case Comment:
                return inBodyComment(t, tb);
            case Doctype:
                return inBodyDoctype(t, tb);
            case StartTag:
                return inBodyStartTag(t, tb);
            case EndTag:
                return inBodyEndTag(t, tb);
            case EOF:
                return inBodyEof(t, tb);
            default:
                throw new UnsupportedOperationException();
        }
    }

    private boolean inBodyStartTag(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inBodyCharacter(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inBodyComment(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inBodyDoctype(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inBodyEndTag(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inBodyText(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inTableProcess(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                return inTableCharacter(t, tb);
            case Comment:
                return inTableComment(t, tb);
            case Doctype:
                return inTableDoctype(t, tb);
            case StartTag:
                return inTableStartTag(t, tb);
            case EndTag:
                return inTableEndTag(t, tb);
            case EOF:
                return inTableEof(t, tb);
            default:
                throw new UnsupportedOperationException();
        }
    }

    private boolean inTableStartTag(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inTableCharacter(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inTableComment(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inTableDoctype(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inTableEndTag(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inTableText(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inFramesetProcess(Token t, HtmlTreeBuilder tb) {
        switch (t.type) {
            case Character:
                return inFramesetCharacter(t, tb);
            case Comment:
                return inFramesetComment(t, tb);
            case Doctype:
                return inFramesetDoctype(t, tb);
            case StartTag:
                return inFramesetStartTag(t, tb);
            case EndTag:
                return inFramesetEndTag(t, tb);
            case EOF:
                return inFramesetEof(t, tb);
            default:
                throw new UnsupportedOperationException();
        }
    }

    private boolean inFramesetStartTag(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inFramesetCharacter(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inFramesetComment(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inFramesetDoctype(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inFramesetEndTag(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean inFramesetText(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }

    private boolean foreignContentProcess(Token t, HtmlTreeBuilder tb) {
        // ... implementation ...
    }
}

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

private boolean beforeHtmlProcess(Token t, HtmlTreeBuilder tb) {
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