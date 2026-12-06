private boolean process(Token t, HtmlTreeBuilder tb) {
    tb.originalState().process(t, tb);
    if (tb.error() || t.type == Token.TokenType.EOF) {
        return true;
    }

    switch (tb.state()) {
        case Initial:
            return Initial.process(t, tb);
        case BeforeHtml:
            return BeforeHtml.process(t, tb);
        case BeforeHead:
            return BeforeHead.process(t, tb);
        case InHead:
            return InHead.process(t, tb);
        case AfterHead:
            return AfterHead.process(t, tb);
        case InBody:
            return InBody.process(t, tb);
        case Text:
            return Text.process(t, tb);
        case InTable:
            return InTable.process(t, tb);
        case InTableText:
            return InTableText.process(t, tb);
        case InCaption:
            return InCaption.process(t, tb);
        case InColumnGroup:
            return InColumnGroup.process(t, tb);
        case InTableBody:
            return InTableBody.process(t, tb);
        case InRow:
            return InRow.process(t, tb);
        case InCell:
            return InCell.process(t, tb);
        case InTemplate:
            return InTemplate.process(t, tb);
        case AfterBody:
            return AfterBody.process(t, tb);
        case InFrameset:
            return InFrameset.process(t, tb);
        case AfterFrameset:
            return AfterFrameset.process(t, tb);
        case AfterAfterBody:
            return AfterAfterBody.process(t, tb);
        case AfterAfterFrameset:
            return AfterAfterFrameset.process(t, tb);
        case ForeignContent:
            return ForeignContent.process(t, tb);
        default:
            throw new UnsupportedOperationException("Unsupported HtmlTreeBuilder state: " + tb.state());
    }
}