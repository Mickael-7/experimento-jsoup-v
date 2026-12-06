    /**
     * Reset the insertion mode by searching up the stack for an appropriate insertion mode.
     */
    boolean resetInsertionMode() {
        final HtmlTreeBuilderState origState = this.state;

        if (stack.isEmpty()) {
            transition(HtmlTreeBuilderState.InBody);
        } else {
            Element currentElement = adjustedCurrentElement();
            if (currentElement != null && isHtmlEl(currentElement)) {
                String name = currentElement.normalName();
                switch (name) {
                    case "td":
                    case "th":
                        transition(HtmlTreeBuilderState.InCell);
                        break;
                    case "tr":
                        transition(HtmlTreeBuilderState.InRow);
                        break;
                    case "tbody":
                    case "thead":
                    case "tfoot":
                        transition(HtmlTreeBuilderState.InTableBody);
                        break;
                    case "caption":
                        transition(HtmlTreeBuilderState.InCaption);
                        break;
                    case "colgroup":
                        transition(HtmlTreeBuilderState.InColumnGroup);
                        break;
                    case "table":
                        transition(HtmlTreeBuilderState.InTable);
                        break;
                    case "template":
                        transition(currentTemplateMode());
                        break;
                    case "head":
                        transition(HtmlTreeBuilderState.InHead);
                        break;
                    case "body":
                        transition(HtmlTreeBuilderState.InBody);
                        break;
                    case "frameset":
                        transition(HtmlTreeBuilderState.InFrameset);
                        break;
                    case "html":
                        transition(headElement == null ? HtmlTreeBuilderState.BeforeHead : HtmlTreeBuilderState.AfterHead);
                        break;
                }
            } else {
                transition(HtmlTreeBuilderState.InBody);
            }
        }

        return state != origState;
    }