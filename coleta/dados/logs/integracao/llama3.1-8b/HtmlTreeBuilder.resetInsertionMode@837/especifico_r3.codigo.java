private boolean resetInsertionMode() {
    int boundary = findBoundary();
    if (boundary == -1)
        return false;

    HtmlTreeBuilderState origState = this.state;

    if (boundary == 0)
        transition(HtmlTreeBuilderState.InBody);
    else
        transition(getStateForBoundary(boundary));

    return state != origState;
}

private int findBoundary() {
    int boundary = -1;
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = stack.get(pos);
        if (isHtmlEl(el)) {
            String name = el.normalName();
            if (name.equals("html") || name.equals("head") || name.equals("body") || name.equals("frameset") || name.equals("table") || name.equals("template")) {
                boundary = pos;
                break;
            }
        }
    }
    return boundary;
}

private HtmlTreeBuilderState getStateForBoundary(int boundary) {
    switch (boundary) {
        case 0:
            return HtmlTreeBuilderState.BeforeHead;
        case 1:
            return HtmlTreeBuilderState.InHead;
        case 2:
            return HtmlTreeBuilderState.AfterHead;
        case 3:
            return HtmlTreeBuilderState.BeforeBody;
        case 4:
            return HtmlTreeBuilderState.InBody;
        case 5:
            return HtmlTreeBuilderState.AfterBody;
        default:
            return HtmlTreeBuilderState.InTable;
    }
}

private void generateImpliedEndTags() {
    generateImpliedEndTags(false);
}

private void generateImpliedEndTags(boolean thorough) {
    int option = thorough ? HtmlTagOptions.ThoroughImpliedEnd : HtmlTagOptions.ImpliedEnd;
    generateImpliedEndTagsInternal(option);
}

private void generateImpliedEndTagsInternal(int option) {
    while (true) {
        if (!hasCurrentElement()) break;
        Tag tag = currentElement().tag();
        if (tag.hasParserOption(option)) {
            pop();
        } else {
            break;
        }
    }
}

private void insertNode(Node node, Element target) {
    if (isHtmlEl(target, InTableFoster)) {
        insertInFosterParent(node);
    } else {
        insertionTarget(target).appendChild(node);
    }
}

private static void insertAdopted(Node node, Element parent, @Nullable Node before) {
    if (node.parent() != null) {
        node.remove();
    }
    if (parent instanceof Document && parent.childrenSize() != 0) {
        return;
    }
    for (Node ancestor = parent; ancestor != null; ancestor = ancestor.parent()) {
        if (ancestor == node) {
            return;
        }
    }
    if (before == null) {
        parent.appendChild(node);
    } else {
        before.before(node);
    }
}

private void doInsertElement(Element el) {
    enforceStackDepthLimit();

    if (formElement != null && isHtmlEl(el, TagFormListed)) {
        formElement.addElement(el);
    }

    // in HTML, the xmlns attribute if set must match what the parser set the tag's namespace to
    if (parser.getErrors().canAddError() && el.hasAttr("xmlns") && !el.attr("xmlns").equals(el.tag().namespace())) {
        error("Invalid xmlns attribute [%s] on tag [%s]", el.attr("xmlns"), el.tagName());
    }

    insertNode(el, currentElOrDoc());
    push(el);
}

@Override
void onNodeInserted(Node node) {
    super.onNodeInserted(node == fragmentRoot && contextElement != null ? contextElement : node);
}

@Override
void onNodeClosed(Node node) {
    super.onNodeClosed(node == fragmentRoot && contextElement != null ? contextElement : node);
}

@Override
boolean isOpen(Element element) {
    return super.isOpen(element == contextElement && fragmentRoot != null ? fragmentRoot : element);
}

@Override
void copyOpenElementsTo(Collection<? super Element> elements) {
    for (Element element : stack) {
        elements.add(insertionTarget(element));
    }
}

boolean onStack(Element el) {
    return stack.contains(el);
}

boolean onStack(String elName) {
    return getFromStack(elName) != null;
}

@Nullable
Element getFromStack(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element next = stack.get(pos);
        if (isHtmlEl(next, elName)) {
            return next;
        }
    }
    return null;
}

boolean removeFromStack(Element el) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element next = stack.get(pos);
        if (next == el) {
            stack.remove(pos);
            onNodeClosed(el);
            return true;
        }
    }
    return false;
}

@Override
void onStackPrunedForDepth(Element element) {
    // handle other effects of popping to keep state correct
    if (element == headElement) {
        headElement = null;
    }
    if (element == formElement) {
        setFormElement(null);
    }
    removeFromActiveFormattingElements(element);
    if (element.nameIs("template")) {
        clearFormattingElementsToLastMarker();
        if (templateModeSize() > 0) {
            popTemplateMode();
        }
        resetInsertionMode();
    } else if (noscriptState != null && element == noscriptState.boundary) {
        restoreNoscriptState();
    }
}

@Nullable
Element popStackToClose(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elName)) {
            return el;
        }
    }
    return null;
}

@Nullable
Element popStackToCloseAnyNamespace(String elName) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (el.nameIs(elName)) {
            return el;
        }
    }
    return null;
}

void popStackToClose(String... elNames) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element el = pop();
        if (isHtmlEl(el, elNames)) {
            break;
        }
    }
}

void clearStackToTableContext() {
    clearStackToContext("table", "template");
}

void clearStackToTableBodyContext() {
    clearStackToContext("tbody", "tfoot", "thead", "template");
}

void clearStackToTableRowContext() {
    clearStackToContext("tr", "template");
}

void clearStackToContext(String... nodeNames) {
    for (int pos = stack.size() - 1; pos >= 0; pos--) {
        Element next = stack.get(pos);
        if (isHtmlEl(next) && (StringUtil.in(next.normalName(), nodeNames) || next.nameIs("html"))) {
            break;
        } else {
            pop();
        }
    }
}

@Nullable
Element aboveOnStack(Element el) {
    if (!onStack(el)) {
        return null;
    }
    for (int pos = stack.size() - 1; pos > 0; pos--) {
        Element next = stack.get(pos);
        if (next == el