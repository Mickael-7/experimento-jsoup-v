private void resetInsertionMode() {
    final HtmlTreeBuilderState origState = this.state;

    if (stack.size() == 0) { // nothing left of stack, just get to body
        transition(HtmlTreeBuilderState.InBody);
    }

    boolean found = false;
    LOOP: for (int pos = stack.size() - 1; pos >= 0; pos--) {
        boolean last = pos == 0;
        Element node = last && fragmentParsing ? contextElement : stack.get(pos);
        String name = node != null && isHtmlEl(node) ? node.normalName() : "";

        switch (name) {
            case "td":
            case "th":
                if (!last) {
                    transition(HtmlTreeBuilderState.InCell);
                    break LOOP;
                }
                break;
            case "tr":
                transition(HtmlTreeBuilderState.InRow);
                break LOOP;
            case "tbody":
            case "thead":
            case "tfoot":
                transition(HtmlTreeBuilderState.InTableBody);
                break LOOP;
            case "caption":
                transition(HtmlTreeBuilderState.InCaption);
                break LOOP;
            case "colgroup":
                transition(HtmlTreeBuilderState.InColumnGroup);
                break LOOP;
            case "table":
                transition(HtmlTreeBuilderState.InTable);
                break LOOP;
            case "template":
                HtmlTreeBuilderState tmplState = currentTemplateMode();
                Validate.notNull(tmplState, "Bug: no template insertion mode on stack!");
                transition(tmplState);
                break LOOP;
            case "head":
                if (!last) {
                    transition(HtmlTreeBuilderState.InHead);
                    break LOOP;
                }
                break;
            case "body":
                transition(HtmlTreeBuilderState.InBody);
                break LOOP;
            case "frameset":
                transition(HtmlTreeBuilderState.InFrameset);
                break LOOP;
            case "html":
                transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                break LOOP;
            case "noscript":
                transition(HtmlTreeBuilderState.InNoscript);
                break LOOP;
            case "math":
                transition(HtmlTreeBuilderState.InMath);
                break LOOP;
            case "svg":
                transition(HtmlTreeBuilderState.InSvg);
                break LOOP;
            case "foreignObject":
                transition(HtmlTreeBuilderState.InForeignObject);
                break LOOP;
            case "iframe":
                transition(HtmlTreeBuilderState.InIFrame);
                break LOOP;
            case "embed":
                transition(HtmlTreeBuilderState.InEmbed);
                break LOOP;
            case "object":
                transition(HtmlTreeBuilderState.InObject);
                break LOOP;
            case "param":
                transition(HtmlTreeBuilderState.InParam);
                break LOOP;
            case "applet":
                transition(HtmlTreeBuilderState.InApplet);
                break LOOP;
            case "script":
                if (!last) {
                    transition(HtmlTreeBuilderState.InScript);
                    break LOOP;
                }
                break;
            case "style":
                if (!last) {
                    transition(HtmlTreeBuilderState.InStyle);
                    break LOOP;
                }
                break;
            case "textarea":
                if (!last) {
                    transition(HtmlTreeBuilderState.InTextarea);
                    break LOOP;
                }
                break;
            case "pre":
                if (!last) {
                    transition(HtmlTreeBuilderState.InPre);
                    break LOOP;
                }
                break;
            case "listing":
                if (!last) {
                    transition(HtmlTreeBuilderState.InListing);
                    break LOOP;
                }
                break;
            case "xmp":
                if (!last) {
                    transition(HtmlTreeBuilderState.InXmp);
                    break LOOP;
                }
                break;
            case "plaintext":
                if (!last) {
                    transition(HtmlTreeBuilderState.InPlaintext);
                    break LOOP;
                }
                break;
            case "address":
                if (!last) {
                    transition(HtmlTreeBuilderState.InAddress);
                    break LOOP;
                }
                break;
            case "ins":
                if (!last) {
                    transition(HtmlTreeBuilderState.InIns);
                    break LOOP;
                }
                break;
            case "del":
                if (!last) {
                    transition(HtmlTreeBuilderState.InDel);
                    break LOOP;
                }
                break;
            case "q":
                if (!last) {
                    transition(HtmlTreeBuilderState.InQ);
                    break LOOP;
                }
                break;
            case "bdo":
                if (!last) {
                    transition(HtmlTreeBuilderState.InBdo);
                    break LOOP;
                }
                break;
            case "big":
                if (!last) {
                    transition(HtmlTreeBuilderState.InBig);
                    break LOOP;
                }
                break;
            case "small":
                if (!last) {
                    transition(HtmlTreeBuilderState.InSmall);
                    break LOOP;
                }
                break;
            case "sub":
                if (!last) {
                    transition(HtmlTreeBuilderState.InSub);
                    break LOOP;
                }
                break;
            case "sup":
                if (!last) {
                    transition(HtmlTreeBuilderState.InSup);
                    break LOOP;
                }
                break;
            case "kbd":
                if (!last) {
                    transition(HtmlTreeBuilderState.InKbd);
                    break LOOP;
                }
                break;
            case "samp":
                if (!last) {
                    transition(HtmlTreeBuilderState.InSamp);
                    break LOOP;
                }
                break;
            case "var":
                if (!last) {
                    transition(HtmlTreeBuilderState.InVar);
                    break LOOP;
                }
                break;
            case "cite":
                if (!last) {
                    transition(HtmlTreeBuilderState.InCite);
                    break LOOP;
                }
                break;
            case "dfn":
                if (!last) {
                    transition(HtmlTreeBuilderState.InDfn);
                    break LOOP;
                }
                break;
            case "abbr":
                if (!last) {
                    transition(HtmlTreeBuilderState.InAbbr);
                    break LOOP;
                }
                break;
            case "acronym":
                if (!last) {
                    transition(HtmlTreeBuilderState.InAcronym);
                    break LOOP;
                }
                break;
            case "b":
                if (!last) {
                    transition(HtmlTreeBuilderState.InB);
                    break LOOP;
                }
                break;
            case "i":
                if (!last) {
                    transition(HtmlTreeBuilderState.InI);
                    break LOOP;
                }
                break;
            case "u":
                if (!last) {
                    transition(HtmlTreeBuilderState.InU);
                    break LOOP;
                }
                break;
            case "s":
                if (!last) {
                    transition(HtmlTreeBuilderState.InS);
                    break LOOP;
                }
                break;
            case "strike":
                if (!last) {
                    transition(HtmlTreeBuilderState.InStrike);
                    break LOOP;
                }
                break;
            case "code":
                if (!last) {
                    transition(HtmlTreeBuilderState.InCode);
                    break LOOP;
                }
                break;
            case "tt":
                if (!last) {
                    transition(HtmlTreeBuilderState.InTT);
                    break LOOP;
                }
                break;
            case "a":
                if (!last) {
                    transition(HtmlTreeBuilderState.InA);
                    break LOOP;
                }
                break;
            case "img":
                if (!last) {
                    transition(HtmlTreeBuilderState.InImg);
                    break LOOP;
                }
                break;
            case "map":
                if (!last) {
                    transition(HtmlTreeBuilderState.InMap);
                    break LOOP;
                }
                break;
            case "area":
                if (!last) {
                    transition(HtmlTreeBuilderState.InArea);
                    break LOOP;
                }
                break;
            case "script":
                if (!last) {
                    transition(HtmlTreeBuilderState.InScript);
                    break LOOP;
                }
                break;
            case "iframe":
                if (!last) {
                    transition(HtmlTreeBuilderState.InIFrame);
                    break LOOP;
                }
                break;
            case "embed":
                if (!last) {
                    transition(HtmlTreeBuilderState.InEmbed);
                    break LOOP;
                }
                break;
            case "object":
                if (!last) {
                    transition(HtmlTreeBuilderState.InObject);
                    break LOOP;
                }
                break;
            case "param":
                if (!last) {
                    transition(HtmlTreeBuilderState.InParam);
                    break LOOP;
                }
                break;
            case "applet":
                if (!last) {
                    transition(HtmlTreeBuilderState.InApplet);
                    break LOOP;
                }
                break;
            case "table":
                if (!last) {
                    transition(HtmlTreeBuilderState.InTable);
                    break LOOP;
                }
                break;
            case "tr":
                if (!last) {
                    transition(HtmlTreeBuilderState.InRow);
                    break LOOP;
                }
                break;
            case "td":
            case "th":
                if (!last) {
                    transition(HtmlTreeBuilderState.InCell);
                    break LOOP;
                }
                break;
            case "caption":
                if (!last) {
                    transition(HtmlTreeBuilderState.InCaption);
                    break LOOP;
                }
                break;
            case "colgroup":
                if (!last) {
                    transition(HtmlTreeBuilderState.InColumnGroup);
                    break LOOP;
                }
                break;
            case "col":
                if (!last) {
                    transition(HtmlTreeBuilderState.InColumn);
                    break LOOP;
                }
                break;
            case "tbody":
            case "thead":
            case "tfoot":
                if (!last) {
                    transition(HtmlTreeBuilderState.InTableBody);
                    break LOOP;
                }
                break;
            case "tfoot":
                if (!last) {
                    transition(HtmlTreeBuilderState.InTableBody);
                    break LOOP;
                }
                break;
            case "tfoot":
                if (!last) {
                    transition(HtmlTreeBuilderState.InTableBody);
                    break LOOP;
                }
                break;
            case "tfoot":
                if