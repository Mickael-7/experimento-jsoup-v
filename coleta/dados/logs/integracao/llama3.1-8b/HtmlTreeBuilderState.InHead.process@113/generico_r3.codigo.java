public boolean process(Token t, HtmlTreeBuilder tb) {
    String stateName = tb.state().name();

    if (stateName.equals("InHead")) {
        return processInHead(t, tb);
    } else if (stateName.equals("InHeadEmpty")) {
        return processInHeadEmpty(t, tb);
    } else if (stateName.equals("InHeadRaw")) {
        return processInHeadRaw(t, tb);
    } else if (stateName.equals("InHeadEnd")) {
        return processInHeadEnd(t, tb);
    } else if (stateName.equals("BeforeHtml")) {
        return processBeforeHtml(t, tb);
    } else if (stateName.equals("Initial")) {
        return processInitial(t, tb);
    } else if (stateName.equals("AfterHead")) {
        return processAfterHead(t, tb);
    } else if (stateName.equals("InBody")) {
        return processInBody(t, tb);
    } else if (stateName.equals("InBodyStartToHead")) {
        return processInBodyStartToHead(t, tb);
    } else if (stateName.equals("InBodyStartPClosers")) {
        return processInBodyStartPClosers(t, tb);
    } else if (stateName.equals("InBodyStartApplets")) {
        return processInBodyStartApplets(t, tb);
    } else if (stateName.equals("InBodyStartMedia")) {
        return processInBodyStartMedia(t, tb);
    } else if (stateName.equals("InBodyStartDrop")) {
        return processInBodyStartDrop(t, tb);
    } else if (stateName.equals("InBodyEndClosers")) {
        return processInBodyEndClosers(t, tb);
    } else if (stateName.equals("InBodyEndOtherErrors")) {
        return processInBodyEndOtherErrors(t, tb);
    } else if (stateName.equals("InBodyEndAdoptionFormatters")) {
        return processInBodyEndAdoptionFormatters(t, tb);
    } else if (stateName.equals("InCellNames")) {
        return processInCellNames(t, tb);
    } else if (stateName.equals("InCellBody")) {
        return processInCellBody(t, tb);
    } else if (stateName.equals("InCellTable")) {
        return processInCellTable(t, tb);
    } else if (stateName.equals("InCellCol")) {
        return processInCellCol(t, tb);
    } else if (stateName.equals("InTableToBody")) {
        return processInTableToBody(t, tb);
    } else if (stateName.equals("InTableAddBody")) {
        return processInTableAddBody(t, tb);
    } else if (stateName.equals("InTableToHead")) {
        return processInTableToHead(t, tb);
    } else if (stateName.equals("InTableEndErr")) {
        return processInTableEndErr(t, tb);
    } else if (stateName.equals("InTableFoster")) {
        return processInTableFoster(t, tb);
    } else if (stateName.equals("InTableBodyExit")) {
        return processInTableBodyExit(t, tb);
    } else if (stateName.equals("InTableBodyEndIgnore")) {
        return processInTableBodyEndIgnore(t, tb);
    } else if (stateName.equals("InRowMissing")) {
        return processInRowMissing(t, tb);
    } else if (stateName.equals("InRowIgnore")) {
        return processInRowIgnore(t, tb);
    } else if (stateName.equals("InTemplateToHead")) {
        return processInTemplateToHead(t, tb);
    } else if (stateName.equals("InTemplateToTable")) {
        return processInTemplateToTable(t, tb);
    } else if (stateName.equals("InTemplateToHtml")) {
        return processInTemplateToHtml(t, tb);
    } else if (stateName.equals("InForeignToHtml")) {
        return processInForeignToHtml(t, tb);
    } else if (stateName.equals("AfterAfterBody")) {
        return processAfterAfterBody(t, tb);
    } else if (stateName.equals("AfterAfterFrameset")) {
        return processAfterAfterFrameset(t, tb);
    } else {
        return processUnknownState(t, tb);
    }
}

private boolean processInHead(Token t, HtmlTreeBuilder tb) {
    // InHead implementation
}

private boolean processInHeadEmpty(Token t, HtmlTreeBuilder tb) {
    // InHeadEmpty implementation
}

private boolean processInHeadRaw(Token t, HtmlTreeBuilder tb) {
    // InHeadRaw implementation
}

private boolean processInHeadEnd(Token t, HtmlTreeBuilder tb) {
    // InHeadEnd implementation
}

private boolean processBeforeHtml(Token t, HtmlTreeBuilder tb) {
    // BeforeHtml implementation
}

private boolean processInitial(Token t, HtmlTreeBuilder tb) {
    // Initial implementation
}

private boolean processAfterHead(Token t, HtmlTreeBuilder tb) {
    // AfterHead implementation
}

private boolean processInBody(Token t, HtmlTreeBuilder tb) {
    // InBody implementation
}

private boolean processInBodyStartToHead(Token t, HtmlTreeBuilder tb) {
    // InBodyStartToHead implementation
}

private boolean processInBodyStartPClosers(Token t, HtmlTreeBuilder tb) {
    // InBodyStartPClosers implementation
}

private boolean processInBodyStartApplets(Token t, HtmlTreeBuilder tb) {
    // InBodyStartApplets implementation
}

private boolean processInBodyStartMedia(Token t, HtmlTreeBuilder tb) {
    // InBodyStartMedia implementation
}

private boolean processInBodyStartDrop(Token t, HtmlTreeBuilder tb) {
    // InBodyStartDrop implementation
}

private boolean processInBodyEndClosers(Token t, HtmlTreeBuilder tb) {
    // InBodyEndClosers implementation
}

private boolean processInBodyEndOtherErrors(Token t, HtmlTreeBuilder tb) {
    // InBodyEndOtherErrors implementation
}

private boolean processInBodyEndAdoptionFormatters(Token t, HtmlTreeBuilder tb) {
    // InBodyEndAdoptionFormatters implementation
}

private boolean processInCellNames(Token t, HtmlTreeBuilder tb) {
    // InCellNames implementation
}

private boolean processInCellBody(Token t, HtmlTreeBuilder tb) {
    // InCellBody implementation
}

private boolean processInCellTable(Token t, HtmlTreeBuilder tb) {
    // InCellTable implementation
}

private boolean processInCellCol(Token t, HtmlTreeBuilder tb) {
    // InCellCol implementation
}

private boolean processInTableToBody(Token t, HtmlTreeBuilder tb) {
    // InTableToBody implementation
}

private boolean processInTableAddBody(Token t, HtmlTreeBuilder tb) {
    // InTableAddBody implementation
}

private boolean processInTableToHead(Token t, HtmlTreeBuilder tb) {
    // InTableToHead implementation
}

private boolean processInTableEndErr(Token t, HtmlTreeBuilder tb) {
    // InTableEndErr implementation
}

private boolean processInTableFoster(Token t, HtmlTreeBuilder tb) {
    // InTableFoster implementation
}

private boolean processInTableBodyExit(Token t, HtmlTreeBuilder tb) {
    // InTableBodyExit implementation
}

private boolean processInTableBodyEndIgnore(Token t, HtmlTreeBuilder tb) {
    // InTableBodyEndIgnore implementation
}

private boolean processInRowMissing(Token t, HtmlTreeBuilder tb) {
    // InRowMissing implementation
}

private boolean processInRowIgnore(Token t, HtmlTreeBuilder tb) {
    // InRowIgnore implementation
}

private boolean processInTemplateToHead(Token t, HtmlTreeBuilder tb) {
    // InTemplateToHead implementation
}

private boolean processInTemplateToTable(Token t, HtmlTreeBuilder tb) {
    // InTemplateToTable implementation
}

private boolean processInTemplateToHtml(Token t, HtmlTreeBuilder tb) {
    // InTemplateToHtml implementation
}

private boolean processInForeignToHtml(Token t, HtmlTreeBuilder tb) {
    // InForeignToHtml implementation
}

private boolean processAfterAfterBody(Token t, HtmlTreeBuilder tb) {
    // AfterAfterBody implementation
}

private boolean processAfterAfterFrameset(Token t, HtmlTreeBuilder tb) {
    // AfterAfterFrameset implementation
}

private boolean processUnknownState(Token t, HtmlTreeBuilder tb) {
    // Unknown state implementation
}